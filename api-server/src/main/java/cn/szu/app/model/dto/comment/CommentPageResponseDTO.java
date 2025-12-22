package cn.szu.app.model.dto.comment;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

@Data
public class CommentPageResponseDTO {
  private List<CommentItem> commentList;
  private Integer page;
  private Integer size;
  private Long total;

  @Data
  public static class CommentItem {
    private Long commentId;
    private AuthorInfoDTO author;
    private String content;
    private String commentTime;
  }
}
