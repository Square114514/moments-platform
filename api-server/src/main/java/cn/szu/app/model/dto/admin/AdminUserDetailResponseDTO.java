package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminUserDetailResponseDTO {
    private Long userId;    // 用户ID
    private String account;    // 账号
    private String nickname;    // 昵称
    private String phoneMasked;    // 屏蔽后的电话号码
    private String registerTime;    // 注册时间
    private String isDisabled;    // 是否禁用
}
