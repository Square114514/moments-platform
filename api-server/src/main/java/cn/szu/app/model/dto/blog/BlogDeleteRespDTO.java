package cn.szu.app.model.dto.blog;

import cn.szu.app.common.enums.BlogStatus;
import lombok.Data;

@Data
public class BlogDeleteRespDTO {
  private Long blogId;
  private BlogStatus status;
}
