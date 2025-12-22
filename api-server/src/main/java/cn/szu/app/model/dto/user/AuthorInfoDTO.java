package cn.szu.app.model.dto.user;

import lombok.Data;

@Data
public class AuthorInfoDTO {
  private Long userId;
  private String nickname;
  private String avatar;
}
