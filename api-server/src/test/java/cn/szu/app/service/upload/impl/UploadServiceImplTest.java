package cn.szu.app.service.upload.impl;

import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.upload.UploadResultDTO;
import cn.szu.app.model.dto.upload.VideoUploadResultDTO;
import cn.szu.app.model.entity.MediaEntity;
import cn.szu.app.service.ffmpeg.FfmpegService;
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
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 上传服务单元测试：说明每个用例的输入数据与预期输出（或异常）。
 */
@ExtendWith(MockitoExtension.class)
class UploadServiceImplTest {

  @Mock
  private MediaMapper mediaMapper;

  @Mock
  private FfmpegService ffmpegService;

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

    uploadService = new UploadServiceImpl(uploadProperties, mediaMapper, ffmpegService);

    ReflectionTestUtils.setField(uploadProperties, "baseUrl", "");
  }

  /**
   *  上传图片单元测试
   */

  /**
   * 输入：合法 PNG 20x10、小文件；预期：生成原图+缩略图、返回 URL，媒体记录入库且尺寸/格式正确。
   */
  @Test
  void uploadImage_success() throws Exception {
    doAnswer(invocation -> {
      MediaEntity media = invocation.getArgument(0);
      media.setMediaId(1L);
      return 1;
    }).when(mediaMapper).insert(any(MediaEntity.class));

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
    assertThat(saved.getPreviewPath()).contains("thumb_");
  }

  /**
   * 输入：content-type=text/plain 但扩展名 png；预期：抛 BusinessException，未入库。
   */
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

  /**
   * 输入：扩展名 gif（不在白名单）；预期：抛 BusinessException，未入库。
   */
  @Test
  void uploadImage_invalidExtension() throws Exception {
    MockMultipartFile file = buildImageFile("bad.gif", "image/gif", 5, 5);

    assertThatThrownBy(() -> uploadService.uploadImage(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("不支持的图片格式");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  /**
   * 输入：超出 5MB 的图片字节；预期：抛 BusinessException，未入库。
   */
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


  /**
   * 上传视频单元测试
   */

  /**
   * 测试: 上传 MP4 成功, 返回正确的DTO
   */
  /**
   * 输入：合法 MP4，小文件，探测元数据宽1920高1080时长12s，成功生成封面。
   * 预期：返回 DTO 含视频/封面 URL 和元数据，视频与封面文件存在，媒体记录入库。
   */
  @Test
  void uploadVideo_success() throws Exception {
    doAnswer(invocation -> {
      MediaEntity media = invocation.getArgument(0);
      media.setMediaId(1L);
      return 1;
    }).when(mediaMapper).insert(any(MediaEntity.class));

    when(ffmpegService.probeVideoMeta(any(Path.class)))
      .thenReturn(new FfmpegService.VideoMeta(1920, 1080, 12L));
    doAnswer(invocation -> {
      Path coverPath = invocation.getArgument(1);
      BufferedImage cover = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
      ImageIO.write(cover, "png", coverPath.toFile());
      return null;
    }).when(ffmpegService).extractFirstFrame(any(Path.class), any(Path.class));

    MockMultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", new byte[10]);
    VideoUploadResultDTO result = uploadService.uploadVideo(file, 1L);

    assertThat(result).isNotNull(); // 不为空
    assertThat(result.getVideoId()).isEqualTo(1L);
    assertThat(result.getVideoDuration()).isEqualTo(12L);
    assertThat(result.getWidth()).isEqualTo(1920);
    assertThat(result.getHeight()).isEqualTo(1080);
    assertThat(result.getVideoUrl()).startsWith("/uploads/videos/");
    assertThat(result.getVideoUrl()).endsWith(".mp4");
    assertThat(result.getPreviewUrl()).startsWith("/uploads/videos/");
    assertThat(result.getPreviewUrl()).endsWith(".png");

    // 存在目录
    Path todayDir = rootDir.resolve("videos").resolve(LocalDate.now().toString());
    assertThat(Files.exists(todayDir)).isTrue();

    // 查找视频与封面
    Path video = findFirstFileWithExtension(todayDir, "mp4");
    Path cover = findFirstFileWithExtension(todayDir, "png");
    assertThat(Files.exists(video)).isTrue();
    assertThat(Files.exists(cover)).isTrue();
    assertThat(cover.getFileName().toString()).startsWith("cover_");

    // 数据库插入
    ArgumentCaptor<MediaEntity> captor = ArgumentCaptor.forClass(MediaEntity.class);
    verify(mediaMapper, times(1)).insert(captor.capture());

    MediaEntity saved = captor.getValue();
    assertThat(saved.getUploaderId()).isEqualTo(1L);
    assertThat(saved.getMediaType()).isEqualTo(MediaTypeEnum.VIDEO);
    assertThat(saved.getFileName()).isEqualTo("video.mp4");
    assertThat(saved.getFileFormat()).isEqualTo("mp4");
    assertThat(saved.getFileSize()).isEqualTo(10);
    assertThat(saved.getMediaPath()).contains("videos/" + LocalDate.now());
    assertThat(saved.getPreviewPath()).contains("cover_");
    assertThat(saved.getPreviewPath()).endsWith(".png");
    assertThat(saved.getWidth()).isEqualTo(1920);
    assertThat(saved.getHeight()).isEqualTo(1080);
    assertThat(saved.getDuration()).isEqualTo(12);
  }

  /**
   * 输入：content-type=text/plain 的 mp4；预期：抛 BusinessException，未入库。
   */
  @Test
  void uploadVideo_invalidContentType() {
    MockMultipartFile file = new MockMultipartFile("file", "video.mp4", "text/plain", new byte[10]);

    assertThatThrownBy(() -> uploadService.uploadVideo(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("仅支持视频类型");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  /**
   * 输入：扩展名 avi（不在白名单）；预期：抛 BusinessException，未入库。
   */
  @Test
  void uploadVideo_invalidExtension() {
    MockMultipartFile file = new MockMultipartFile("file", "video.avi", "video/avi", new byte[10]);

    assertThatThrownBy(() -> uploadService.uploadVideo(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("不支持的视频格式");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  /**
   * 输入：空文件 mp4；预期：抛 BusinessException，未入库。
   */
  @Test
  void uploadVideo_emptyFile() {
    MockMultipartFile file = new MockMultipartFile("file", "video.mp4", "video/mp4", new byte[0]);

    assertThatThrownBy(() -> uploadService.uploadVideo(file, 1L))
      .isInstanceOf(BusinessException.class)
      .hasMessageContaining("文件为空");

    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

  /**
   * 辅助方法
   */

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

  private static Path findFirstFileWithExtension(Path dir, String ext) throws IOException {
    String suffix = "." + ext.toLowerCase();
    try (Stream<Path> stream = Files.list(dir)) {
      return stream
        .filter(p -> p.getFileName().toString().toLowerCase().endsWith(suffix))
        .findFirst()
        .orElseThrow();
    }
  }
}
