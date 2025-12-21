package cn.szu.app.model.dto.user;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequestDTO {
    
    @Size(min = 2, max = 10, message = "昵称长度应在2到10之间")
    private String nickname;    // 昵称
    private Integer gender; // 性别
    private LocalDate birthday; // 出生日期
    private String avatar;  // 用户头像
    private String phoneNumber; // 电话号码
    private String bio; // 个人介绍
}
