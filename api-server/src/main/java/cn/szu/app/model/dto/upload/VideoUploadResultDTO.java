package cn.szu.app.model.dto.upload;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VideoUploadResultDTO {
  private Long videoId;
  private String videoUrl;
  private String previewUrl;
  private Long videoDuration;
  private String originalName;
  private Integer width;
  private Integer height;
  private Long size;
}
