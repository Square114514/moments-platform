package cn.szu.app.model.dto.blog;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BlogPostRequestV2DTO {
    @NotBlank
    private String content;

    @NotNull
    @Valid
    private List<MediaObject> mediaList;
}
