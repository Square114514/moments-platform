package cn.szu.app.model.dto.admin;

import lombok.Data;

import java.util.List;

@Data
public class AdminUserBatchStatusRequestDTO {
  private List<Long> userIds;
  private Boolean isDisabled;
}
