package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminUserStatusUpdateRequestDTO {
    private Boolean isDisabled; // 是否禁用
}