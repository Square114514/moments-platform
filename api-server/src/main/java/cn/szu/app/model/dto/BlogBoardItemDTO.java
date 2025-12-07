package cn.szu.app.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class BlogBoardItemDTO {
  private Long blogId;
  private AuthorDTO author;
  private String content;
  private Integer commentCount;
  private String publishTime;   // 先用字符串，格式和前端约定
  private List<String> images;
}
