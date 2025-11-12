package cn.szu.app.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateDTO {
    @NotNull
    private Long id;

    @Size(min = 2, max = 20)
    private String nickname;

    @Size(max = 255)
    private String avatarUrl;
}
