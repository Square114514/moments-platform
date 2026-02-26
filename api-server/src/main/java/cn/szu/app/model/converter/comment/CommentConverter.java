package cn.szu.app.model.converter.comment;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.dto.comment.CommentReplyPageResponseDTO;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.entity.CommentEntity;

import java.util.Collections;
import java.util.List;

/**
 * 评论相关 Entity -> DTO 转换（仅做装配，不做查询或业务校验）
 */
public class CommentConverter {

  public static CommentCreateResponseDTO toCreateResponseDTO(
    CommentEntity entity,
    AuthorInfoDTO author
  ) {
    if (entity == null) {
      return null;
    }

    CommentCreateResponseDTO dto = new CommentCreateResponseDTO();
    dto.setCommentId(entity.getCommentId());
    dto.setBlogId(entity.getBlogId());
    Long rootId = entity.getRootCommentId() == null ? entity.getCommentId() : entity.getRootCommentId();
    dto.setRootId(rootId);
    Long parentId = entity.getParentCommentId() == null ? 0L : entity.getParentCommentId();
    dto.setParentId(parentId);
    dto.setReplyToUserId(entity.getReplyToUserId());
    dto.setAuthor(author);
    dto.setContent(entity.getContent());
    dto.setCommentTime(DateFormatUtils.formatLocalDateTime(entity.getCommentTime()));
    return dto;
  }

  public static CommentPageResponseDTO.CommentItem toRootCommentItem(
    CommentEntity entity,
    AuthorInfoDTO author,
    int replyCount,
    List<CommentPageResponseDTO.ReplyItem> replies
  ) {
    if (entity == null) {
      return null;
    }
    CommentPageResponseDTO.CommentItem item = new CommentPageResponseDTO.CommentItem();
    item.setCommentId(entity.getCommentId());
    Long rootId = entity.getRootCommentId() == null ? entity.getCommentId() : entity.getRootCommentId();
    item.setRootId(rootId);
    item.setParentId(0L);
    item.setAuthor(author);
    item.setReplyToUserId(entity.getReplyToUserId());
    item.setContent(entity.getContent());
    item.setCommentTime(DateFormatUtils.formatLocalDateTime(entity.getCommentTime()));
    item.setReplyCount(replyCount);
    item.setReplies(replies != null ? replies : Collections.emptyList());
    return item;
  }

  public static CommentPageResponseDTO.ReplyItem toReplyItem(
    CommentEntity entity,
    AuthorInfoDTO author,
    AuthorInfoDTO replyToAuthor
  ) {
    if (entity == null) {
      return null;
    }
    CommentPageResponseDTO.ReplyItem item = new CommentPageResponseDTO.ReplyItem();
    item.setCommentId(entity.getCommentId());
    Long rootId = entity.getRootCommentId() == null ? entity.getCommentId() : entity.getRootCommentId();
    item.setRootId(rootId);
    Long parentId = entity.getParentCommentId() == null ? 0L : entity.getParentCommentId();
    item.setParentId(parentId);
    item.setAuthor(author);
    item.setReplyToUserId(entity.getReplyToUserId());
    item.setReplyToAuthor(replyToAuthor);
    item.setContent(entity.getContent());
    item.setCommentTime(DateFormatUtils.formatLocalDateTime(entity.getCommentTime()));
    return item;
  }

  public static CommentPageResponseDTO buildCommentPageResponseDTO(
    int page,
    int size,
    long total,
    List<CommentPageResponseDTO.CommentItem> commentList
  ) {
    CommentPageResponseDTO dto = new CommentPageResponseDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setCommentList(commentList != null ? commentList : Collections.emptyList());
    return dto;
  }

  public static CommentReplyPageResponseDTO buildReplyPageResponseDTO(
    int page,
    int size,
    long total,
    List<CommentPageResponseDTO.ReplyItem> replies
  ) {
    CommentReplyPageResponseDTO dto = new CommentReplyPageResponseDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setReplies(replies != null ? replies : Collections.emptyList());
    return dto;
  }
}
