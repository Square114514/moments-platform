package cn.szu.app.model.dto.upload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class UploadResultDTO {
  private Long imageId;
  private String imageURL; // 原图链接
  private String thumbURL; // 缩略图链接
  private String originalName;
  private Integer width;
  private Integer height;
  private Long size; // 辅助前端判断是否加载原图
}
