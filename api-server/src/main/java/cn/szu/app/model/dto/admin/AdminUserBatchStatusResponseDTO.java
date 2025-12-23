package cn.szu.app.model.dto.admin;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class AdminUserBatchStatusResponseDTO {
    private List<UserStatus> userList;

    @Getter
    @Setter
    public static class UserStatus {
      private Long userId;
      private Boolean isDisabled;
      private String updateTime;
    }
}

