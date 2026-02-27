package cn.szu.app.model.dto.comment;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

/**
 * POST /api/blogs/{blogId}/comments 的 data 响应体
 */
@Data
public class CommentCreateResponseDTO {
  private Long commentId;
  private Long blogId;
  /** 根评论ID，顶层=自身 */
  private Long rootId;
  /** 父评论ID，顶层=0 */
  private Long parentId;
  /** 被回复的用户ID，顶层=0或null */
  private Long replyToUserId;
  private AuthorInfoDTO author; // 字段名必须叫 author，与接口约定一致
  private String content;
  private String commentTime;
}
