package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.admin.AdminBlogDetailResponseDTO;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateRequestDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateResponseDTO;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.service.admin.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final AdminService adminService;

  public AdminController(AdminService adminService) {
    this.adminService = adminService;
  }

  @GetMapping("/blogs")
  public ApiResponse<AdminBlogPageResponseDTO> adminBlogPage(
    HttpServletRequest request,
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false) String status,
    @RequestParam(required = false) String startTime,
    @RequestParam(required = false) String endTime,
    @RequestParam(required = false, defaultValue = "time") String sort,
    @RequestParam(required = false) String publisherKeyword) {

      AdminBlogPageResponseDTO dto = adminService.getBlogPage(
        request, page, size, status, startTime, endTime, sort, publisherKeyword);

      return ApiResponse.ok(dto);
  }

  @DeleteMapping("/blogs/{blogId}")
  public ApiResponse<BlogDeleteRespDTO> adminBlogDelete(@PathVariable("blogId") Long blogId) {

    BlogDeleteRespDTO dto = adminService.deleteBlog(blogId);

    return ApiResponse.ok(dto);
  }

  @GetMapping("/blogs/{blogId}")
  public ApiResponse<AdminBlogDetailResponseDTO> adminBlogDetail(@PathVariable("blogId") Long blogId) {

    AdminBlogDetailResponseDTO dto = adminService.getBlogDetail(blogId);

    return ApiResponse.ok(dto);
  }

  @PatchMapping("/users/{userId}/status")
  public ApiResponse<AdminUserStatusUpdateResponseDTO> adminUpdateUserStatus(
    @PathVariable("userId") Long userId,
    @RequestBody AdminUserStatusUpdateRequestDTO requestDTO) {

    AdminUserStatusUpdateResponseDTO dto = adminService.updateUserStatus(userId, requestDTO);

    return ApiResponse.ok(dto);
  }

}
