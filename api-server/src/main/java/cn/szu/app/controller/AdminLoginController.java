package cn.szu.app.controller;


import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.AdminInfoDTO;
import cn.szu.app.model.dto.AdminLoginRequestDTO;
import cn.szu.app.model.dto.AdminLoginRespDTO;
import cn.szu.app.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminLoginController {
  private final AdminService adminService;

  public AdminLoginController(AdminService adminService) {
    this.adminService = adminService;
  }

  @PostMapping("/login")
  public ApiResponse<AdminLoginRespDTO> login(HttpServletRequest request, @RequestBody AdminLoginRequestDTO dto) {
      String token = adminService.login(dto);

      AdminInfoDTO infoDto = new AdminInfoDTO();
      AdminLoginRespDTO respDto = new AdminLoginRespDTO();

      infoDto.setUserId((Long) request.getAttribute("currAdminId"));
      infoDto.setUsername(adminService.getAccountByToken(token));
      respDto.setToken(token);
      respDto.setAdminInfo(infoDto);

      return ApiResponse.ok(respDto);
  }
}
