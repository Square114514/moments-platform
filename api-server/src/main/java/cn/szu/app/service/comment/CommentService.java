package cn.szu.app.service.comment;

import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.dto.comment.CommentReplyPageResponseDTO;


public interface CommentService {

  /**
   * 在指定动态下新增一条评论/回复
   */
  CommentCreateResponseDTO addComment(Long blogId, Long userId, String content, Long parentId, Long replyToUserId);

  /**
   * 分页查询指定动态下的顶层评论（带子回复预览）
   */
  CommentPageResponseDTO getCommentsByBlogId(Long blogId, int page, int size, int childPreviewSize);

  /**
   * 分页查询某根评论下的子回复
   */
  CommentReplyPageResponseDTO getRepliesByRootCommentId(Long rootCommentId, int page, int size);

  /**
   * 删除当前用户自己的某条评论
   * @param commentId 评论ID
   * @param userId 当前登录用户ID
   * @return true 表示删除成功，false 表示评论不存在或不属于该用户
   */
  boolean deleteComment(Long commentId, Long userId);
}
