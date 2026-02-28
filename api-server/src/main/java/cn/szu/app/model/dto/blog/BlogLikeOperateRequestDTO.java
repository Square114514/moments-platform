package cn.szu.app.model.dto.blog;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlogLikeOperateRequestDTO {
  @NotNull(message = "blogId 不能为空")
  private Long blogId;
}
