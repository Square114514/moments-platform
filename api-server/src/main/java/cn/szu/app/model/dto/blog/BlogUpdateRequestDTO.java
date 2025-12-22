package cn.szu.app.model.dto.blog;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogUpdateRequestDTO {
    @NotBlank
    String content;
}
