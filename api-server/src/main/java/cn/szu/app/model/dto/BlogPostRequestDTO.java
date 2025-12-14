package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class BlogPostRequestDTO {
  private String content;
  private Long[] imageIdList;
}
