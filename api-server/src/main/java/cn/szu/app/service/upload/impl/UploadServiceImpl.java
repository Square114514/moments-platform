package cn.szu.app.service.upload.impl;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.ImageThumbnailUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.upload.UploadResultDTO;
import cn.szu.app.model.entity.MediaEntity;

import cn.szu.app.service.upload.UploadService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
public class UploadServiceImpl implements UploadService {
  private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
  private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png");

  private final UploadProperties uploadProperties;
  private final MediaMapper mediaMapper;

  public UploadServiceImpl(UploadProperties uploadProperties, MediaMapper mediaMapper) {
    this.uploadProperties = uploadProperties;
    this.mediaMapper = mediaMapper;
  }

  @Override
  public UploadResultDTO uploadImage(MultipartFile file, Long uploaderId) {

    validate(file);

    String root = uploadProperties.getRoot();
    String publicPrefix = uploadProperties.getPublicPrefix();
    String baseURL = uploadProperties.getBaseUrl();

    String originalFilename = file.getOriginalFilename();
    String ext = getExtension(originalFilename).toLowerCase();

    String safeName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
    String thumbName = "thumb_" + safeName;
    LocalDate today = LocalDate.now();

    Integer width;
    Integer height;

    Path dir = Paths.get(root, "images", today.toString());
    Path originalPath = dir.resolve(safeName);
    Path thumbPath = dir.resolve(thumbName);

    // 相对路径
    String relativeOriginalPath = "images/" + today + "/" + safeName;
    String relativeThumbPath = "images/" + today + "/" + thumbName;

    try {
      Files.createDirectories(dir);

      try (InputStream in = file.getInputStream()) {
        Files.copy(in, originalPath, StandardCopyOption.REPLACE_EXISTING);
      }

      BufferedImage img = ImageIO.read(originalPath.toFile());
      if (img == null) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "非法图片");
      }
      width = img.getWidth();
      height = img.getHeight();

      ImageThumbnailUtils.generateThumbnail(
        originalPath, thumbPath, uploadProperties.getThumbWidth()
      );

    } catch (Exception e) {
      try { Files.deleteIfExists(originalPath); } catch (Exception ignore) {}
      try { Files.deleteIfExists(thumbPath); } catch (Exception ignore) {}
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "上传失败");
    }


    // 对外 URL（返回给前端）
    String originalUrl = baseURL + publicPrefix + "/" + relativeOriginalPath;
    String thumbnailUrl = baseURL + publicPrefix + "/" + relativeThumbPath;

    // 落库
    MediaEntity media = new MediaEntity();
    media.setUploaderId(uploaderId);
    
    media.setMediaType(MediaTypeEnum.IMAGE);
    media.setMediaPath(relativeOriginalPath);
    media.setThumbnailPath(relativeThumbPath);
    media.setFileSize(file.getSize());
    media.setFileFormat(ext);
    media.setWidth(width);
    media.setHeight(height);


    try {
      mediaMapper.insert(media);
    } catch (Exception e) {
      // 数据库失败补偿：删文件
      try { Files.deleteIfExists(originalPath); } catch (Exception ignore) {}
      try { Files.deleteIfExists(thumbPath); } catch (Exception ignore) {}
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "文件记录保存失败");
    }

    return new UploadResultDTO(
      media.getMediaId(),
      originalUrl,
      thumbnailUrl,
      file.getOriginalFilename(),
      width,
      height,
      file.getSize()
    );
  }


  /**
   *  校验图片格式
   *
   * @param file 待校验的图片
   */
  public void validate(MultipartFile file) {
    // 空文件校验
    if(file == null || file.isEmpty()) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "文件为空");
    }

    // 图片大小校验
    if(file.getSize() > MAX_IMAGE_SIZE) {
      throw new BusinessException(ErrorCode.PARAM_INVALID, "图片过大");
    }

    // Content-type 粗校验
    String contentType = file.getContentType();
    if(contentType == null || !contentType.startsWith("image/")) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "仅支持图片类型");
    }

    // 后缀校验(图片类型校验)
    String originalFilename = file.getOriginalFilename();
    String ext =getExtension(originalFilename);
    if(!ALLOWED_EXT.contains(ext)) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "不支持的图片格式");
    }
  }

  /**
   * 辅助方法：获取文件扩展名
   *
   * @param filename 文件名
   * @return 文件扩展名
   */
  private static String getExtension(String filename) {
    if(filename == null) {
      return "";
    }
    int i = filename.lastIndexOf(".");
    return i >= 0 ? filename.substring(i + 1) : "";
  }
}
