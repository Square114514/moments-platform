package cn.szu.app.service.comment.impl;

import cn.szu.app.common.enums.CommentStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.blog.BlogConverter;
import cn.szu.app.model.converter.comment.CommentConverter;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.service.comment.CommentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

  private final CommentMapper commentMapper;
  private final UserMapper userMapper;

  public CommentServiceImpl(CommentMapper commentMapper, UserMapper userMapper) {
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
  }

  /**
   * 新增评论
   * POST /api/blogs/{blogId}/comments
   */
  @Override
  public CommentCreateResponseDTO addComment(Long blogId, Long userId, String content, Long parentId) {

    CommentEntity entity = new CommentEntity();
    entity.setBlogId(blogId);
    entity.setUserId(userId);
    entity.setContent(content);


    entity.setStatus(CommentStatus.ENABLED.getCode());
    entity.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    entity.setCommentTime(LocalDateTime.now());
    entity.setUpdateTime(LocalDateTime.now());

    // 处理父评论 / 根评论
    if (parentId == null || parentId == 0L) {
      entity.setParentCommentId(null);
      entity.setRootCommentId(null);
    } else {
      entity.setParentCommentId(parentId);

      CommentEntity parent = commentMapper.selectById(parentId);
      if (parent != null) {
        Long rootId = parent.getRootCommentId();
        entity.setRootCommentId(rootId != null ? rootId : parentId);
      } else {
        entity.setRootCommentId(parentId);
      }
    }

    commentMapper.insert(entity);

    UserEntity userEntity = userMapper.selectById(userId);
    AuthorInfoDTO author = BlogConverter.toAuthorInfoDTO(userEntity);

    return CommentConverter.toCreateResponseDTO(entity, author, parentId);
  }

  /**
   * 按 blogId 分页查询评论
   * GET /api/blogs/{blogId}/comments
   */
  @Override
  public CommentPageResponseDTO getCommentsByBlogId(Long blogId, int page, int size) {

    Page<CommentEntity> mpPage = new Page<>(page, size);

    LambdaQueryWrapper<CommentEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(CommentEntity::getBlogId, blogId)

      .eq(CommentEntity::getStatus, CommentStatus.ENABLED.getCode())
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode())
      .orderByDesc(CommentEntity::getCommentTime);

    Page<CommentEntity> resultPage = commentMapper.selectPage(mpPage, wrapper);
    List<CommentEntity> records = resultPage.getRecords();

    if (records == null || records.isEmpty()) {
      return CommentConverter.buildCommentPageResponseDTO(page, size, 0L, Collections.emptyList());
    }

    Set<Long> userIds = records.stream()
      .map(CommentEntity::getUserId)
      .collect(Collectors.toSet());

    List<UserEntity> userList = userMapper.selectBatchIds(userIds);
    Map<Long, AuthorInfoDTO> authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
      .stream()
      .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));

    List<CommentPageResponseDTO.CommentItem> itemList =
      CommentConverter.toCommentItemList(records, authorMap);

    return CommentConverter.buildCommentPageResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      itemList
    );
  }

  /**
   * 删除评论（只能删自己的，软删）
   */
  @Override
  public boolean deleteComment(Long commentId, Long userId) {

    CommentEntity entity = commentMapper.selectById(commentId);
    if (entity == null) {
      return false;
    }
    if (!Objects.equals(entity.getUserId(), userId)) {
      return false;
    }


    if (Objects.equals(entity.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      return false;
    }

    entity.setIsDeleted(DeleteFlag.DELETED.getCode());
    entity.setStatus(CommentStatus.DISABLED.getCode());
    entity.setUpdateTime(LocalDateTime.now());

    return commentMapper.updateById(entity) > 0;
  }
}
