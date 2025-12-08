package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class UserLoginResponseDTO {
    private String token; // 登录成功后返回的认证令牌
    private UserObj userObj;

    @Data
    public static class UserObj {
        private Long userId; // 用户ID
        private String username; // 账号
        private String nickName; // 昵称
        private String avatar; // 用户头像
        private String phoneNumber; // 电话号码
        private Integer status; // 用户状态（如 0: 正常, 1: 禁用）
        private String registrationDate; // 用户注册时间
    }
}
