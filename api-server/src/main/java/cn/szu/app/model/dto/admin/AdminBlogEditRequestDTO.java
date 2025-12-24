package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminBlogEditRequestDTO {
  private String content;
  private int status;
}
