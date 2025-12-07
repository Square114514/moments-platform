package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class CommentDTO {
  private Long commentId;
  private Long blogId;
  private CommentUserDTO user;
  private String content;
  private String commentTime;
  private Long parentId;
}
