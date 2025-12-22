package cn.szu.app.model.dto.admin;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class AdminBlogDetailResponseDTO {
  private Long blogId;
  private AdminBlogPageResponseDTO.PublisherInfoDTO publisher;
  private String content;
  private List<MediaInfoDTO> mediaList;
  private String status;
  private Long likeCount;
  private Long commentCount;
  private String publishTime;
  private String updatedTime;
  private boolean isDeleted;

  @Getter
  @Setter
  public static class MediaInfoDTO {
    private String mediaType;
    private Long mediaId;
    private String url;
    private String previewUrl;
    private String width;
    private String height;
    private int duration;
  }
}
