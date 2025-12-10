package cn.szu.app.model.converter;

import cn.szu.app.model.dto.CommentDTO;
import cn.szu.app.model.dto.CommentPageDTO;
import cn.szu.app.model.dto.CommentUserDTO;
import cn.szu.app.model.entity.CommentEntity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论相关 Entity <-> DTO 转换
 */
public class CommentConverter {

  /** 时间格式，可按前端约定再修改 */
  private static final DateTimeFormatter DEFAULT_TIME_FORMATTER =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /** 将时间统一转成字符串 */
  private static String formatTime(Object time) {
    if (time == null) {
      return null;
    }
    if (time instanceof LocalDateTime ldt) {
      return ldt.format(DEFAULT_TIME_FORMATTER);
    }
    if (time instanceof Timestamp ts) {
      return ts.toLocalDateTime().format(DEFAULT_TIME_FORMATTER);
    }
    return time.toString();
  }

  /**
   * 单条 CommentEntity -> CommentDTO
   *
   * @param entity  评论实体
   * @param userDTO 已经查好的评论用户信息（CommentUserDTO），可能为 null
   */
  public static CommentDTO toCommentDTO(CommentEntity entity, CommentUserDTO userDTO) {
    if (entity == null) {
      return null;
    }
    CommentDTO dto = new CommentDTO();
    dto.setCommentId(entity.getCommentId());
    dto.setBlogId(entity.getBlogId());
    dto.setUser(userDTO);
    dto.setContent(entity.getContent());
    dto.setCommentTime(formatTime(entity.getCommentTime()));

    // parentId：顶级评论可以约定为 0 或 null，这里先约定为 0
    Long parentId = entity.getParentCommentId();
    if (parentId == null) {
      parentId = 0L;
    }
    dto.setParentId(parentId);

    return dto;
  }

  /**
   * 多条 CommentEntity -> List<CommentDTO>
   *
   * @param entities 评论实体列表
   * @param userMap  key = userId, value = CommentUserDTO
   */
  public static List<CommentDTO> toCommentDTOList(List<CommentEntity> entities,
                                                  Map<Long, CommentUserDTO> userMap) {
    if (entities == null || entities.isEmpty()) {
      return Collections.emptyList();
    }
    return entities.stream()
      .map(e -> {
        CommentUserDTO userDTO = null;
        if (userMap != null) {
          userDTO = userMap.get(e.getUserId());
        }
        return toCommentDTO(e, userDTO);
      })
      .collect(Collectors.toList());
  }

  /**
   * 组装分页 CommentPageDTO：/api/blogs/{blogId}/comments
   */
  public static CommentPageDTO buildCommentPageDTO(int page,
                                                   int size,
                                                   long total,
                                                   List<CommentDTO> commentList) {
    CommentPageDTO dto = new CommentPageDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setCommentList(commentList != null ? commentList : Collections.emptyList());
    return dto;
  }
}
