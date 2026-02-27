package cn.szu.app.model.dto.comment;

import lombok.Data;

@Data
public class CommentCreateRequestDTO {
  private String content;
  /** 父评论ID，顶层为0 */
  private Long parentId;
  /** 被回复的用户ID，可选，缺省时服务端自动取父评论作者 */
  private Long replyToUserId;
}
