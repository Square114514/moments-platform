package cn.szu.app.model.dto.user;

import java.time.LocalDate;

import lombok.Data;

@Data
public class UserInfoDTO {
    private Long userId; // 用户ID
    private String account; // 账号
    private String nickname; // 昵称
    private Integer gender; // 性别
    private String bio; // 个人介绍
    private LocalDate birthday; // 出生日期
    private String avatar; // 用户头像
    private String phoneNumber; // 电话号码
    private String registrationDate; // 注册时间
}
