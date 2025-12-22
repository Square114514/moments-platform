package cn.szu.app.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.admin.AdminBlogDetailResponseDTO;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.dto.admin.AdminUserPageResponseDTO;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.service.admin.AdminService;
import jakarta.servlet.http.HttpServletRequest;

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

  @GetMapping("/users")
  public ApiResponse<AdminUserPageResponseDTO> adminUserPage(
    @RequestParam(defaultValue = "1") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(required = false) String keyword,
    @RequestParam(required = false) Boolean isDisabled,
    @RequestParam(required = false, defaultValue = "time") String sort) {
    AdminUserPageResponseDTO dto = adminService.getUserPage(
      page, size, keyword, sort);
    
    return ApiResponse.ok(dto);
  }
}
