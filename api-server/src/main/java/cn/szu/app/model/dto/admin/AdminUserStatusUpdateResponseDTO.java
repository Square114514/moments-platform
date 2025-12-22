package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminUserStatusUpdateResponseDTO {
    private Long userId;    // 用户ID
    private Boolean isDisabled; // 是否禁用
    private String updateTime;  // 更新时间
}