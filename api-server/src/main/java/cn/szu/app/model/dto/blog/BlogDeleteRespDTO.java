package cn.szu.app.model.dto.blog;

import cn.szu.app.common.enums.BlogStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlogDeleteRespDTO {
  private Long blogId;
  private BlogStatus status;
  private boolean deleted;
}
