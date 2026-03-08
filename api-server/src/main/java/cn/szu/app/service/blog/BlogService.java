package cn.szu.app.service.blog;

import cn.szu.app.model.dto.blog.*;
import jakarta.servlet.http.HttpServletRequest;

public interface BlogService {

  /*获取动态看板分页数*/
  BlogBoardResponseDTO getBlogBoard(int page, int size, String sort, Long currUserId);

  /*获取动态看板分页数V2*/
  BlogBoardResponseV2DTO getBlogBoardV2(int page, int size, String sort, Long currUserId);

  /*获取当前用户自己的动态列表*/
  MyBlogResponseDTO getMyBlogs(Long userId, int page, int size, String sort);

  /*获取当前用户自己的动态列表V2*/
  MyBlogResponseV2DTO getMyBlogsV2(Long currUserId, int page, int size, String sort);

  /*根据 blogId 获取动态详情*/
  BlogDetailResponseDTO getBlogDetail(Long blogId, Long currUserId);

  /*根据 blogId 获取动态详情V2*/
  BlogDetailResponseV2DTO getBlogDetailV2(Long blogId, Long currUserId);

  /*发布动态*/
  BlogPostRespDTO postBlog(HttpServletRequest request, BlogPostRequestDTO dto);

  /* 发布动态V2 */
  BlogPostResponeseV2DTO postBlogV2(Long userId, BlogPostRequestV2DTO dto);

  /* 修改动态V2 */
  BlogUpdateResponeseDTO updatePost(Long userId, Long blogId, BlogUpdateRequestDTO dto);

  /*删除动态*/
  BlogDeleteRespDTO deleteBlog(Long userId, Long blogId);

  /*点赞/取消点赞*/
  BlogLikeOperateResponseDTO likeOperate(Long userId, Long blogId);
  /*获取动态的点赞用户列表*/
  BlogLikeListResponseDTO getLikeList(Long blogId, int page, int size);
  /*模糊搜索动态*/
  BlogSearchResponseDTO searchBlog(BlogSearchRequestDTO dto);


}
