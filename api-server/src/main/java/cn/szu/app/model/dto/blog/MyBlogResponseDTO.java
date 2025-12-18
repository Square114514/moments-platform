package cn.szu.app.model.dto.blog;

import lombok.Data;

import java.util.List;

/**
 * GET /api/my/blogs 的 data 响应体
 * 对齐字段：blogList/page/size/total
 */
@Data
public class MyBlogResponseDTO {

  private List<BlogItem> blogList;
  private Integer page;
  private Integer size;
  private Long total;

  @Data
  public static class BlogItem {
    private Long blogId;
    private List<String> images;
    private String content;
    private Integer commentCount;
    private String publishTime;
  }
}
