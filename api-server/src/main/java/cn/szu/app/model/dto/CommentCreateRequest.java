package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class CommentCreateRequest {
  private String content;
  private Long parentId; // 前端默认传 0
}
