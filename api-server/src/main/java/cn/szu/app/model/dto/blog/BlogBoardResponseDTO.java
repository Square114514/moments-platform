package cn.szu.app.model.dto.blog;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

/**
 * GET /api/blogs 的 data 响应体
 * 对齐字段：blogList/page/size/total
 */
@Data
public class BlogBoardResponseDTO {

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
    private List<String> images;
  }
}
