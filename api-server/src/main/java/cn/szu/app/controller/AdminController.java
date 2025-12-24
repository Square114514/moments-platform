package cn.szu.app.controller;

import org.springframework.web.bind.annotation.*;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.admin.*;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.model.dto.admin.AdminBlogDetailResponseDTO;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.dto.admin.AdminUserDetailDTO;
import cn.szu.app.model.dto.admin.AdminUserListResponseDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateRequestDTO;
import cn.szu.app.model.dto.admin.AdminUserStatusUpdateResponseDTO;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.service.admin.AdminService;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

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
  public ApiResponse<AdminUserListResponseDTO> adminUOerList(
    @RequestParam(defaultValue = "1") int page,
    @RequestParam(defaultValue = "15") int size,
    @RequestParam(required = false) String keyword,
    @RequestParam(required = false, defaultValue = "time") String sort) {
    // sort 参数合法性校验
    if (!"time".equals(sort)) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "排序方式暂只支持 time"
      );
    }

    AdminUserListResponseDTO dto = adminService.getUserList(
      page, size, keyword, sort);

    return ApiResponse.ok(dto);
  }

  @GetMapping("/users/{userId}")
  public ApiResponse<AdminUserDetailDTO> adminUserDetail(@PathVariable("userId") Long userId) {
    AdminUserDetailDTO dto = adminService.getUserDetail(userId);
    return ApiResponse.ok(dto);
  }

  @PatchMapping("/users/{userId}/status")
  public ApiResponse<AdminUserStatusUpdateResponseDTO> adminUpdateUserStatus(
    @PathVariable("userId") Long userId,
    @RequestBody AdminUserStatusUpdateRequestDTO requestDTO) {

    AdminUserStatusUpdateResponseDTO dto = adminService.updateUserStatus(userId, requestDTO);

    return ApiResponse.ok(dto);
  }
  @PostMapping("/users/batch-status")
  public ApiResponse<AdminUserBatchStatusResponseDTO> adminUserBatchStatus(@RequestBody AdminUserBatchStatusRequestDTO dto) {

    AdminUserBatchStatusResponseDTO result = adminService.setUserBatchStatus(dto.getUserIds(), dto.getIsDisabled());

    return ApiResponse.ok(result);
  }

  @PostMapping("/blogs/batch-delete")
  public ApiResponse<AdminBlogBatchDeleteResponseDTO> adminBlogBatchDelete(@RequestBody AdminBlogBatchDeleteRequestDTO dto) {

    AdminBlogBatchDeleteResponseDTO result = adminService.deleteBlogBatch(dto.getBlogIds());

    return ApiResponse.ok(result);
  }

  @PatchMapping("/blogs/{blogId}")
  public ApiResponse<AdminBlogEditResponseDTO> adminBlogEdit(@PathVariable("blogId") Long blogId, @RequestBody AdminBlogEditRequestDTO dto) {

    AdminBlogEditResponseDTO result = adminService.editBlog(blogId, dto);

    return ApiResponse.ok(result);
  }

}
