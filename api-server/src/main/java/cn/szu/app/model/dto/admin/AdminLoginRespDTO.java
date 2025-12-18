package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminLoginRespDTO {
  private String token;
  private AdminInfoDTO adminInfo;
}
