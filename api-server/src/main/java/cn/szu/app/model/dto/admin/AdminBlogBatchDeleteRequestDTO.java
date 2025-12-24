package cn.szu.app.model.dto.admin;

import lombok.Data;

import java.util.List;

@Data
public class AdminBlogBatchDeleteRequestDTO {
  private List<Long> blogIds;
}
