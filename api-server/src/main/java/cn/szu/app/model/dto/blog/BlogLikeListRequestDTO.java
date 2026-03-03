package cn.szu.app.model.dto.blog;

import lombok.Data;

@Data
public class BlogLikeListRequestDTO {
  private Long blogId;
  private Integer page;
  private Integer size;
}
