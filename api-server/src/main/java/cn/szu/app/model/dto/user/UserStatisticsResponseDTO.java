package cn.szu.app.model.dto.user;

import lombok.Data;

@Data
public class UserStatisticsResponseDTO {
  private int blogCount;
  private int likeCount;
  private int followCount;
  private int fansCount;
}
