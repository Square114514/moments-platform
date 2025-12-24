package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminUserDetailDTO {
    private Long userId; // 用户ID
    private String account; // 账号
    private String nickname; // 昵称
    private String phoneMasked; //  masked 手机号
    private String registerTime; // 注册时间
    private Boolean isDisabled; // 是否禁用
}
