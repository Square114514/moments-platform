package cn.szu.app.model.dto.blog;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

/**
 * GET /api/v2/blogs 的 data 响应体
 * 对齐字段：blogList/page/size/total
 * 每条动态：blogId/author/content/commentCount/publishTime/mediaList
 */
@Data
public class BlogBoardResponseV2DTO {

  private List<BlogItem> blogList;
  private Integer page;
  private Integer size;
  private Long total;

  @Data
  public static class BlogItem {
    private Long blogId;
    private AuthorInfoDTO author;
    private String content;
    private Integer commentCount;
    private Integer likeCount;
    private Boolean isLiked;
    private String publishTime;
    private List<MediaItem> mediaList;
  }

  @Data
  public static class MediaItem {
    private String mediaType;   // image / video ...
    private String url;

    // 以下为可选字段
    private Integer width;
    private Integer height;
    private String previewUrl;
    private Integer duration;
  }
}
