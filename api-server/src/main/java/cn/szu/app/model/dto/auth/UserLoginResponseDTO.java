package cn.szu.app.model.dto.auth;

import lombok.Data;

@Data
public class UserLoginResponseDTO {
    private String token; // 登录成功后返回的认证令牌
    private User user;

    @Data
    public static class User {
        private Long userId; // 用户ID
        private String account; // 账号
        private String nickname; // 昵称
        private String avatar; // 用户头像
        private String phoneNumber; // 电话号码
        private Integer status; // 用户状态（如 0: 正常, 1: 禁用）
        private String registrationDate; // 用户注册时间
    }
}
