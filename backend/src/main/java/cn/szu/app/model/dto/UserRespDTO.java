package cn.szu.app.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserRespDTO {
  private Long id;
  private String nickname;
  private String avatarUrl;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
