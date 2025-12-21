package cn.szu.app.model.dto.blog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MediaObject {
    @NotBlank
    String mediaType;

    @NotNull
    Long mediaId;

    Long duration; // 视频时长，单位秒（可选）
}
