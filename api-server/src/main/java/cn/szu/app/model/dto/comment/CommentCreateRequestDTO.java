package cn.szu.app.model.dto.comment;

import lombok.Data;

@Data
public class CommentCreateRequestDTO {
  private String content;
  private Long parentId; // 前端默认传 0
}
