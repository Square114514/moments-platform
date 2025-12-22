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
  private AuthorInfoDTO author; // 字段名必须叫 author，和接口文档一致
  private String content;
  private String commentTime;
  private Long parentId;
}
