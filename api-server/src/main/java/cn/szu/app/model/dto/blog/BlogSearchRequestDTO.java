package cn.szu.app.model.dto.blog;

import lombok.Data;

@Data
public class BlogSearchRequestDTO {
  private int page;
  private int size;
  private String keyword;
  private String sort;
}
