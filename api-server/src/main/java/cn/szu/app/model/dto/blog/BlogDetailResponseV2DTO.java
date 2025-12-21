package cn.szu.app.model.dto.blog;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

@Data
public class BlogDetailResponseV2DTO {

  private Long blogId;
  private String content;

  /** 是否编辑过 */
  private Boolean isEdited;

  /** 当前用户是否可编辑（仅作者本人为 true；未登录必为 false） */
  private Boolean canEdit;

  private List<MediaItem> mediaList;

  private AuthorInfoDTO author;

  private Integer commentCount;

  /** 发布时间 */
  private String publishTime;

  /** 更新时间 */
  private String updateTime;

  @Data
  public static class MediaItem {
    /** "image" 或 "video" */
    private String mediaType;
    private String url;
    private Integer width;
    private Integer height;
    private String previewUrl;
    private Integer duration; // video 才有
  }
}
