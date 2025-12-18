package cn.szu.app.service.admin;

import cn.szu.app.model.dto.admin.AdminLoginRequestDTO;

public interface AdminService {
  String login(AdminLoginRequestDTO dto);
  Long getAdminIdByToken(String token);
  String getAccountByToken(String token);
}
