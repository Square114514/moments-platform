package cn.szu.app.service.upload.impl;

import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.upload.UploadResultDTO;
import cn.szu.app.model.entity.MediaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UploadServiceImplTest {

  @Mock
  private MediaMapper mediaMapper;

  private UploadServiceImpl uploadService;

  private UploadProperties uploadProperties;

  private Path rootDir;

  @BeforeEach
  void setUp() throws IOException {
    // 每个用例使用独立的临时目录
    rootDir = Files.createTempDirectory("upload-test-");
    uploadProperties = new UploadProperties();
    uploadProperties.setRoot(rootDir.toString());
    uploadProperties.setPublicPrefix("/uploads");
    uploadProperties.setThumbWidth(50);

    uploadService = new UploadServiceImpl(uploadProperties, mediaMapper);

    ReflectionTestUtils.setField(uploadProperties, "baseUrl", "");

  }

  @Test
  void uploadImage_success() throws Exception {
    MockMultipartFile file = buildImageFile("pic.png", "image/png", 20, 10);

    UploadResultDTO result = uploadService.uploadImage(file, 123L);

    assertThat(result).isNotNull();
    assertThat(result.getImageURL()).startsWith("/uploads/images/");

    Path todayDir = rootDir.resolve("images").resolve(LocalDate.now().toString());
    assertThat(Files.exists(todayDir)).isTrue();

    // 查找原图和缩略图文件
    Path original = findFirstFile(todayDir, false);
    Path thumb = todayDir.resolve("thumb_" + original.getFileName());
    assertThat(Files.exists(original)).isTrue();
    assertThat(Files.exists(thumb)).isTrue();

    ArgumentCaptor<MediaEntity> captor = ArgumentCaptor.forClass(MediaEntity.class);
    verify(mediaMapper, times(1)).insert(captor.capture());

    MediaEntity saved = captor.getValue();
    assertThat(saved.getUploaderId()).isEqualTo(123L);
    assertThat(saved.getFileFormat()).isEqualTo("png");
    assertThat(saved.getWidth()).isEqualTo(20);
    assertThat(saved.getHeight()).isEqualTo(10);
    assertThat(saved.getMediaPath()).contains("images/" + LocalDate.now());
    assertThat(saved.getThumbnailPath()).contains("thumb_");
  }

  @Test
  void uploadImage_invalidContentType() throws Exception {
    MockMultipartFile file = new MockMultipartFile(
      "file", "a.png", "text/plain", buildImageBytes(5, 5)
    );

    assertThatThrownBy(() -> uploadService.uploadImage(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("仅支持图片类型");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  @Test
  void uploadImage_invalidExtension() throws Exception {
    MockMultipartFile file = buildImageFile("bad.gif", "image/gif", 5, 5);

    assertThatThrownBy(() -> uploadService.uploadImage(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("不支持的图片格式");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  @Test
  void uploadImage_oversize() throws Exception {
    byte[] oversized = new byte[(int) (5 * 1024 * 1024 + 1)];
    MockMultipartFile file = new MockMultipartFile(
      "file", "big.png", "image/png", oversized
    );

    assertThatThrownBy(() -> uploadService.uploadImage(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("图片过大");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  private static MockMultipartFile buildImageFile(String name, String contentType, int width, int height) throws IOException {
    return new MockMultipartFile("file", name, contentType, buildImageBytes(width, height));
  }

  private static byte[] buildImageBytes(int width, int height) throws IOException {
    BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ImageIO.write(img, "png", out);
    return out.toByteArray();
  }

  private static Path findFirstFile(Path dir, boolean includeThumb) throws IOException {
    try (Stream<Path> stream = Files.list(dir)) {
      return stream
        .filter(p -> includeThumb || !p.getFileName().toString().startsWith("thumb_"))
        .findFirst()
        .orElseThrow();
    }
  }
}
