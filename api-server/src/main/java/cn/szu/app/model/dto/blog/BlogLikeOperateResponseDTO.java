package cn.szu.app.model.dto.blog;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlogLikeOperateResponseDTO {
  private Integer currentLikeCount;
}
