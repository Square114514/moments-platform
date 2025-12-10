package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class AuthorDTO {
  private Long userId;
  private String nickname;
  private String avatar;
}
