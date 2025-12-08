package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class UserRegisterResponseDTO {
    private Long userId;    // 用户ID
    private String username; // 账号
    private String nickName; // 昵称
    private String phoneNumber; // 电话号码
    private String avatar; // 用户头像
}