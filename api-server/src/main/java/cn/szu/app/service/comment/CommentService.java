package cn.szu.app.service.comment;

import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;


public interface CommentService {

  /**
   * 在指定动态下新增一条评论
   */
  CommentCreateResponseDTO addComment(Long blogId, Long userId, String content, Long parentId);
  /**
   * 分页查询某条动态下的评论列表
   */
  CommentPageResponseDTO getCommentsByBlogId(Long blogId, int page, int size);

  /**
   * 删除当前用户自己的某条评论
   * @param commentId 评论ID
   * @param userId 当前登录用户ID
   * @return true 表示删除成功；false 表示评论不存在或不属于该用户
   */
  boolean deleteComment(Long commentId, Long userId);
}
