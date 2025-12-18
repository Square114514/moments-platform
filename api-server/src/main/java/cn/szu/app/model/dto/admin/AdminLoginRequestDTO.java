package cn.szu.app.model.dto.admin;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminLoginRequestDTO {
  @Size(max = 32)
  private String loginIdentifier;

  @Size(max = 100)
  private String password;
}
