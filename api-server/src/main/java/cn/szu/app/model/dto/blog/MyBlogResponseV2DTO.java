package cn.szu.app.model.dto.blog;

import lombok.Data;

import java.util.List;

/**
 * GET /api/v2/my/blogs 的 data 响应体
 * 对齐字段：blogList/page/size/total
 */
@Data
public class MyBlogResponseV2DTO {

  private List<BlogItem> blogList;
  private Integer page;
  private Integer size;
  private Long total;

  @Data
  public static class BlogItem {
    private Long blogId;
    private String content;
    private List<MediaItem> mediaList;
    private Integer commentCount;
    private Integer likeCount;
    private String publishTime;
  }

  @Data
  public static class MediaItem {
    private String mediaType;
    private String url;
    private Integer width;
    private Integer height;
    private String previewUrl;
    private Integer duration;
  }
}
