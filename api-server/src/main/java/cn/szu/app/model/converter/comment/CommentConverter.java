package cn.szu.app.model.converter.comment;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.entity.CommentEntity;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论相关 Entity -> DTO 转换
 * 只做“拼装返回体”，不做数据库查询、不做业务校验
 */
public class CommentConverter {

  /**
   * 单条 CommentEntity -> CommentCreateResponseDTO
   * 用于：POST /api/blogs/{blogId}/comments
   *
   * @param entity   评论实体
   * @param author   已查好的作者信息（AuthorInfoDTO），可为 null
   * @param parentId parentId 约定：顶级评论为 0（或你 service 传入的实际值）
   */
  public static CommentCreateResponseDTO toCreateResponseDTO(
    CommentEntity entity,
    AuthorInfoDTO author,
    Long parentId
  ) {
    if (entity == null) {
      return null;
    }

    CommentCreateResponseDTO dto = new CommentCreateResponseDTO();
    dto.setCommentId(entity.getCommentId());
    dto.setBlogId(entity.getBlogId());
    dto.setAuthor(author);
    dto.setContent(entity.getContent());
    dto.setCommentTime(DateFormatUtils.formatLocalDateTime(entity.getCommentTime()));

    Long pid = parentId;
    if (pid == null) {
      pid = entity.getParentCommentId();
    }
    dto.setParentId(pid == null ? 0L : pid);

    return dto;
  }

  /**
   * 单条 CommentEntity -> CommentPageResponseDTO.CommentItem
   * 用于：GET /api/blogs/{blogId}/comments 列表项
   */
  public static CommentPageResponseDTO.CommentItem toCommentItemDTO(
    CommentEntity entity,
    AuthorInfoDTO author
  ) {
    if (entity == null) {
      return null;
    }

    CommentPageResponseDTO.CommentItem item = new CommentPageResponseDTO.CommentItem();
    item.setCommentId(entity.getCommentId());
    item.setAuthor(author);
    item.setContent(entity.getContent());
    item.setCommentTime(DateFormatUtils.formatLocalDateTime(entity.getCommentTime()));
    return item;
  }

  /**
   * 多条 CommentEntity -> List<CommentItem>
   *
   * @param entities 评论实体列表
   * @param authorMap key=userId, value=AuthorInfoDTO
   */
  public static List<CommentPageResponseDTO.CommentItem> toCommentItemList(
    List<CommentEntity> entities,
    Map<Long, AuthorInfoDTO> authorMap
  ) {
    if (entities == null || entities.isEmpty()) {
      return Collections.emptyList();
    }

    return entities.stream()
      .map(e -> {
        AuthorInfoDTO author = null;
        if (authorMap != null) {
          author = authorMap.get(e.getUserId());
        }
        return toCommentItemDTO(e, author);
      })
      .collect(Collectors.toList());
  }

  /**
   * 组装分页 CommentPageResponseDTO：GET /api/blogs/{blogId}/comments
   */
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
}
