package cn.szu.app.service.upload.impl;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.ImageThumbnailUtils;
import cn.szu.app.common.utils.UrlGenerator;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.upload.UploadResultDTO;
import cn.szu.app.model.dto.upload.VideoUploadResultDTO;
import cn.szu.app.model.entity.MediaEntity;

import cn.szu.app.service.ffmpeg.FfmpegService;
import cn.szu.app.service.upload.UploadService;
import lombok.extern.slf4j.Slf4j;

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

/**
 * 上传服务实现：负责图片、视频文件的校验、落盘、生成预览和入库。
 */
@Slf4j
@Service
public class UploadServiceImpl implements UploadService {
  private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
  private static final long MAX_VIDEO_SIZE = 25 * 1024 * 1024; // 25MB
  private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png");
  private static final Set<String> ALLOWED_VIDEO_EXT = Set.of("mp4", "mov");

  private final UploadProperties uploadProperties;
  private final MediaMapper mediaMapper;
  private final FfmpegService ffmpegService;

  public UploadServiceImpl(UploadProperties uploadProperties, MediaMapper mediaMapper, FfmpegService ffmpegService) {
    this.uploadProperties = uploadProperties;
    this.mediaMapper = mediaMapper;
    this.ffmpegService = ffmpegService;
  }

  /**
   * 图片上传：校验 -> 存储原图 -> 生成缩略图 -> 保存媒体记录。
   */
  @Override
  public UploadResultDTO uploadImage(MultipartFile file, Long uploaderId) {

    validateImage(file);

    String root = uploadProperties.getRoot();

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
    String originalUrl = UrlGenerator.makeResourseUrl(relativeOriginalPath, uploadProperties);
    String thumbnailUrl = UrlGenerator.makeResourseUrl(relativeThumbPath, uploadProperties);

    // 落库
    MediaEntity media = new MediaEntity();
    media.setUploaderId(uploaderId);
    
    media.setMediaType(MediaTypeEnum.IMAGE);
    media.setMediaPath(relativeOriginalPath);
    media.setPreviewPath(relativeThumbPath);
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
   * 视频上传：校验 -> 存储视频 -> 抽取封面 -> 读取元数据 -> 保存媒体记录。
   */
  @Override
  public VideoUploadResultDTO uploadVideo(MultipartFile file, Long uploaderId) {
    long startTimeMs = System.currentTimeMillis();
    validateVideo(file);

    String root = uploadProperties.getRoot();

    String originalFilename = file.getOriginalFilename();
    String ext = getExtension(originalFilename).toLowerCase();

    String baseName = UUID.randomUUID().toString().replace("-", "");
    String safeName = baseName + "." + ext;
    String coverName = "cover_" + baseName + ".png";
    LocalDate today = LocalDate.now();

    Path dir = Paths.get(root, "videos", today.toString());
    Path videoPath = dir.resolve(safeName);
    Path coverPath = dir.resolve(coverName);

    String relativeVideoPath = "videos/" + today + "/" + safeName;
    String relativeCoverPath = "videos/" + today + "/" + coverName;

    log.info(
      "Uploading video: uploaderId={}, originalFilename={}, size={}, ext={}, relativeVideoPath={}, relativeCoverPath={}",
      uploaderId, originalFilename, file.getSize(), ext, relativeVideoPath, relativeCoverPath
    );

    try {
      Files.createDirectories(dir);

      try (InputStream in = file.getInputStream()) {
        Files.copy(in, videoPath, StandardCopyOption.REPLACE_EXISTING);
      }

      ffmpegService.extractFirstFrame(videoPath, coverPath);

    } catch (Exception e) {
      log.warn(
        "Upload video failed during file/cover generation: uploaderId={}, originalFilename={}, videoPath={}, coverPath={}",
        uploaderId, originalFilename, videoPath, coverPath, e
      );
      try { Files.deleteIfExists(videoPath); } catch (Exception ignore) {}
      try { Files.deleteIfExists(coverPath); } catch (Exception ignore) {}
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "上传失败");
    }

    long durationSeconds;
    int videoWidth = 0;
    int videoHeight = 0;
    try {
      FfmpegService.VideoMeta meta = ffmpegService.probeVideoMeta(videoPath);
      durationSeconds = meta.durationSeconds();
      videoWidth = meta.width();
      videoHeight = meta.height();
    } catch (Exception e) {
      log.warn(
        "Probe video meta failed: uploaderId={}, originalFilename={}, videoPath={}",
        uploaderId, originalFilename, videoPath, e
      );
      try { Files.deleteIfExists(videoPath); } catch (Exception ignore) {}
      try { Files.deleteIfExists(coverPath); } catch (Exception ignore) {}
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "获取视频时长失败");
    }

    String videoUrl = UrlGenerator.makeResourseUrl(relativeVideoPath, uploadProperties);
    String previewUrl = UrlGenerator.makeResourseUrl(relativeCoverPath, uploadProperties);

    MediaEntity media = new MediaEntity();
    media.setUploaderId(uploaderId);
    media.setFileName(originalFilename);
    media.setMediaType(MediaTypeEnum.VIDEO);
    media.setMediaPath(relativeVideoPath);
    media.setPreviewPath(relativeCoverPath);
    media.setFileSize(file.getSize());
    media.setFileFormat(ext);
    media.setWidth(videoWidth > 0 ? videoWidth : 0);
    media.setHeight(videoHeight > 0 ? videoHeight : 0);
    media.setDuration((int) durationSeconds);

    try {
      mediaMapper.insert(media);
    } catch (Exception e) {
      log.error(
        "Insert video media record failed: uploaderId={}, originalFilename={}, mediaPath={}, previewPath={}",
        uploaderId, originalFilename, relativeVideoPath, relativeCoverPath, e
      );
      try { Files.deleteIfExists(videoPath); } catch (Exception ignore) {}
      try { Files.deleteIfExists(coverPath); } catch (Exception ignore) {}
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "文件记录保存失败");
    }

    log.info(
      "Upload video success: mediaId={}, uploaderId={}, durationSeconds={}, costMs={}",
      media.getMediaId(), uploaderId, durationSeconds, System.currentTimeMillis() - startTimeMs
    );

    return new VideoUploadResultDTO(
      media.getMediaId(),
      videoUrl,
      previewUrl,
      durationSeconds,
      originalFilename,
      media.getWidth(),
      media.getHeight(),
      file.getSize()
    );
  }

  /**
   *  校验图片格式
   *
   * @param file 待校验的图片
   */
  public void validateImage(MultipartFile file) {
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
    if(!ALLOWED_IMAGE_EXT.contains(ext)) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "不支持的图片格式");
    }
  }

  /**
   * 校验视频文件
   * 
   * @param file 待校验的视频
   */
  public void validateVideo(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "文件为空");
    }

    if (file.getSize() > MAX_VIDEO_SIZE) {
      throw new BusinessException(ErrorCode.PARAM_INVALID, "视频过大");
    }

    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("video/")) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "仅支持视频类型");
    }

    String originalFilename = file.getOriginalFilename();
    String ext = getExtension(originalFilename).toLowerCase();
    if (!ALLOWED_VIDEO_EXT.contains(ext)) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "不支持的视频格式");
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
