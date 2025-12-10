package cn.szu.app.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class MyBlogItemDTO {
  private Long blogId;
  private List<String> images;
  private String content;
  private Integer commentCount;
  private String publishTime;
}
