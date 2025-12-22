package cn.szu.app.model.dto.blog;

import lombok.Data;

@Data
public class BlogPostRequestDTO {
  private String content;
  private Long[] imageIdList;
}
