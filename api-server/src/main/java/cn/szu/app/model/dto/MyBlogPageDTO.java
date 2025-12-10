package cn.szu.app.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class MyBlogPageDTO {
  private List<MyBlogItemDTO> blogList;
  private Integer page;
  private Integer size;
  private Long total;
}
