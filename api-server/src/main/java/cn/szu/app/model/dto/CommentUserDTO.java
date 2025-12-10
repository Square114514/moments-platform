package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class CommentUserDTO {
  private Long userId;
  private String nickname;
  private String avatar;
}
