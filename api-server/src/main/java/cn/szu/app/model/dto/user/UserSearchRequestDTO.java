package cn.szu.app.model.dto.user;

import lombok.Data;

@Data
public class UserSearchRequestDTO {
  private int page;
  private int size;
  private String keyword;
  private String sort;
}
