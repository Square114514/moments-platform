package cn.szu.app.service.admin;

import cn.szu.app.model.dto.admin.*;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface AdminService {
  String login(AdminLoginRequestDTO dto);
  Long getAdminIdByToken(String token);
  String getAccountByToken(String token);
  AdminBlogPageResponseDTO getBlogPage(
    HttpServletRequest request,
    int page,
    int size,
    String status,
    String startTime,
    String endTime,
    String sort,
    String publisherKeyword);
  BlogDeleteRespDTO deleteBlog(Long blogId);
  AdminBlogDetailResponseDTO getBlogDetail(Long blogId);
  AdminUserListResponseDTO getUserList(
    int page,
    int size,
    String keyword,
    String sort);
  AdminUserDetailDTO getUserDetail(Long userId);
  AdminUserStatusUpdateResponseDTO updateUserStatus(Long userId, AdminUserStatusUpdateRequestDTO requestDTO);
  AdminUserBatchStatusResponseDTO setUserBatchStatus(List<Long> userIds, Boolean isDisabled);
  AdminBlogBatchDeleteResponseDTO deleteBlogBatch(List<Long> blogIds);
  AdminBlogEditResponseDTO editBlog(Long blogId, AdminBlogEditRequestDTO dto);
}
