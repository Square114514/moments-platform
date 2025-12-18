package cn.szu.app.model.dto.user;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequestDTO {
    
    @Size(min = 2, max = 10, message = "昵称长度应在2到10之间")
    private String nickname;

    String avatar;
    
    private String phoneNumber;
}
