package cn.szu.app.model.dto.auth;

import lombok.Data;

@Data
public class UserRegisterResponseDTO {
    private Long userId;    // 用户ID
    private String account; // 账号
    private String nickname; // 昵称
    private String phoneNumber; // 电话号码
    private String avatar; // 用户头像
}
