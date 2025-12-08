package cn.szu.app.model.dto;

import lombok.Data;

@Data
public class AdminLoginRespDTO {
  private String token;
  private AdminInfoDTO adminInfo;
}
