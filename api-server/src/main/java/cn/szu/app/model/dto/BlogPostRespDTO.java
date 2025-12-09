package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class BlogPostRespDTO {
  private Long blogId;
  private Integer status;
  private String publishTime;
}
