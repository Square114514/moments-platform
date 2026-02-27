package cn.szu.app.model.dto.comment;

import lombok.Data;

import java.util.List;

/**
 * 分页获取子回复列表
 */
@Data
public class CommentReplyPageResponseDTO {
  private List<CommentPageResponseDTO.ReplyItem> replies;
  private Integer page;
  private Integer size;
  private Long total;
}
