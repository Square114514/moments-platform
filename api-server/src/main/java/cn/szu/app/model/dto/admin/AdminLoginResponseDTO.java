package cn.szu.app.model.dto.admin;

import lombok.Data;

@Data
public class AdminLoginResponseDTO {
  private String token;
  private AdminInfoDTO adminInfo;
}
