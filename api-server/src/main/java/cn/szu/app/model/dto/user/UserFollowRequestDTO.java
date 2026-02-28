package cn.szu.app.model.dto.user;

import lombok.Data;

@Data
public class UserFollowRequestDTO {
  private Long targetUserId;
  private String action;
}
