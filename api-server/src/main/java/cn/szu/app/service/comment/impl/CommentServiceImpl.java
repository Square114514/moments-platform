package cn.szu.app.service.comment.impl;

import cn.szu.app.common.enums.CommentStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.blog.BlogConverter;
import cn.szu.app.model.converter.comment.CommentConverter;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.dto.comment.CommentReplyPageResponseDTO;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.service.comment.CommentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

  private final CommentMapper commentMapper;
  private final UserMapper userMapper;
  private final BlogMapper blogMapper;

  public CommentServiceImpl(CommentMapper commentMapper, UserMapper userMapper, BlogMapper blogMapper) {
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
    this.blogMapper = blogMapper;
  }

  @Override
  public CommentCreateResponseDTO addComment(Long blogId, Long userId, String content, Long parentId, Long replyToUserId) {
    if (blogId == null || blogId <= 0 || userId == null || userId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "参数非法");
    }

    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已删除");
    }

    CommentEntity parent = null;
    Long normalizedParentId = (parentId == null ? 0L : parentId);
    if (normalizedParentId > 0) {
      parent = commentMapper.selectById(normalizedParentId);
      if (parent == null
        || !Objects.equals(parent.getBlogId(), blogId)
        || !Objects.equals(parent.getIsDeleted(), DeleteFlag.NOT_DELETED.getCode())
        || !Objects.equals(parent.getStatus(), CommentStatus.ENABLED.getCode())) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "父评论不存在或不可用");
      }
    }

    CommentEntity entity = new CommentEntity();
    entity.setBlogId(blogId);
    entity.setUserId(userId);
    entity.setContent(content);
    entity.setStatus(CommentStatus.ENABLED.getCode());
    entity.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    entity.setCommentTime(LocalDateTime.now());
    entity.setUpdateTime(LocalDateTime.now());

    if (parent == null) {
      entity.setParentCommentId(null);
      entity.setRootCommentId(null);
      entity.setReplyToUserId(null);
    } else {
      entity.setParentCommentId(parent.getCommentId());
      Long rootId = parent.getRootCommentId() != null ? parent.getRootCommentId() : parent.getCommentId();
      entity.setRootCommentId(rootId);

      Long targetReplyUser = replyToUserId != null && replyToUserId > 0 ? replyToUserId : parent.getUserId();
      entity.setReplyToUserId(targetReplyUser);
    }

    commentMapper.insert(entity);

    UserEntity userEntity = userMapper.selectById(userId);
    AuthorInfoDTO author = BlogConverter.toAuthorInfoDTO(userEntity);

    return CommentConverter.toCreateResponseDTO(entity, author);
  }

  @Override
  public CommentPageResponseDTO getCommentsByBlogId(Long blogId, int page, int size, int childPreviewSize) {
    Page<CommentEntity> mpPage = new Page<>(page, size);

    LambdaQueryWrapper<CommentEntity> rootWrapper = new LambdaQueryWrapper<>();
    rootWrapper.eq(CommentEntity::getBlogId, blogId)
      .isNull(CommentEntity::getParentCommentId)
      .eq(CommentEntity::getStatus, CommentStatus.ENABLED.getCode())
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode())
      .orderByDesc(CommentEntity::getCommentTime);

    Page<CommentEntity> resultPage = commentMapper.selectPage(mpPage, rootWrapper);
    List<CommentEntity> roots = resultPage.getRecords();

    if (roots == null || roots.isEmpty()) {
      return CommentConverter.buildCommentPageResponseDTO(page, size, 0L, Collections.emptyList());
    }

    List<Long> rootIds = roots.stream().map(CommentEntity::getCommentId).toList();

    // 统计子回复数量
    Map<Long, Integer> replyCountMap = new HashMap<>();
    QueryWrapper<CommentEntity> countQw = new QueryWrapper<>();
    countQw.in("root_comment_id", rootIds)
      .eq("status", CommentStatus.ENABLED.getCode())
      .eq("is_deleted", DeleteFlag.NOT_DELETED.getCode())
      .select("root_comment_id AS rootId", "COUNT(1) AS cnt")
      .groupBy("root_comment_id");
    List<Map<String, Object>> countRows = commentMapper.selectMaps(countQw);
    if (countRows != null) {
      for (Map<String, Object> row : countRows) {
        Object ridObj = row.get("rootId");
        Object cntObj = row.get("cnt");
        if (ridObj == null) {
          ridObj = row.get("root_comment_id");
        }
        if (ridObj != null) {
          long rid = ((Number) ridObj).longValue();
          int cnt = cntObj == null ? 0 : ((Number) cntObj).intValue();
          replyCountMap.put(rid, cnt);
        }
      }
    }

    // 子回复预览
    int previewSize = Math.max(childPreviewSize, 0);
    List<CommentEntity> previewReplies = Collections.emptyList();
    if (previewSize > 0) {
      LambdaQueryWrapper<CommentEntity> replyWrapper = new LambdaQueryWrapper<>();
      replyWrapper.in(CommentEntity::getRootCommentId, rootIds)
        .eq(CommentEntity::getStatus, CommentStatus.ENABLED.getCode())
        .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode())
        .orderByAsc(CommentEntity::getCommentTime);
      previewReplies = commentMapper.selectList(replyWrapper);
    }

    Map<Long, List<CommentEntity>> replyGroupMap = new HashMap<>();
    if (previewReplies != null && !previewReplies.isEmpty()) {
      for (CommentEntity reply : previewReplies) {
        Long rid = reply.getRootCommentId();
        if (rid == null) {
          continue;
        }
        List<CommentEntity> list = replyGroupMap.computeIfAbsent(rid, id -> new ArrayList<>());
        if (list.size() < previewSize) {
          list.add(reply);
        }
      }
    }

    // 准备 author 映射（根 + 预览回复 + 被回复用户）
    Set<Long> userIds = new HashSet<>();
    roots.forEach(r -> userIds.add(r.getUserId()));
    if (previewReplies != null) {
      for (CommentEntity reply : previewReplies) {
        userIds.add(reply.getUserId());
        if (reply.getReplyToUserId() != null && reply.getReplyToUserId() > 0) {
          userIds.add(reply.getReplyToUserId());
        }
      }
    }

    Map<Long, AuthorInfoDTO> authorMap = Collections.emptyMap();
    if (!userIds.isEmpty()) {
      List<UserEntity> userList = userMapper.selectBatchIds(userIds);
      authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
        .stream()
        .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));
    }

    List<CommentPageResponseDTO.CommentItem> items = new ArrayList<>();
    for (CommentEntity root : roots) {
      List<CommentPageResponseDTO.ReplyItem> replies = new ArrayList<>();
      List<CommentEntity> replyEntities = replyGroupMap.getOrDefault(root.getCommentId(), Collections.emptyList());
      for (CommentEntity reply : replyEntities) {
        AuthorInfoDTO replyAuthor = authorMap.get(reply.getUserId());
        AuthorInfoDTO replyToAuthor = reply.getReplyToUserId() == null ? null : authorMap.get(reply.getReplyToUserId());
        CommentPageResponseDTO.ReplyItem item = CommentConverter.toReplyItem(reply, replyAuthor, replyToAuthor);
        if (item != null) {
          replies.add(item);
        }
      }

      AuthorInfoDTO author = authorMap.get(root.getUserId());
      int replyCount = replyCountMap.getOrDefault(root.getCommentId(), 0);
      items.add(CommentConverter.toRootCommentItem(root, author, replyCount, replies));
    }

    return CommentConverter.buildCommentPageResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }

  @Override
  public CommentReplyPageResponseDTO getRepliesByRootCommentId(Long rootCommentId, int page, int size) {
    if (rootCommentId == null || rootCommentId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "rootCommentId 非法");
    }

    CommentEntity root = commentMapper.selectById(rootCommentId);
    if (root == null || !Objects.equals(root.getIsDeleted(), DeleteFlag.NOT_DELETED.getCode())
      || !Objects.equals(root.getStatus(), CommentStatus.ENABLED.getCode())) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "根评论不存在或不可用");
    }

    Page<CommentEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<CommentEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(CommentEntity::getRootCommentId, rootCommentId)
      .eq(CommentEntity::getStatus, CommentStatus.ENABLED.getCode())
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode())
      .orderByAsc(CommentEntity::getCommentTime);

    Page<CommentEntity> resultPage = commentMapper.selectPage(mpPage, wrapper);
    List<CommentEntity> replies = resultPage.getRecords();

    if (replies == null || replies.isEmpty()) {
      return CommentConverter.buildReplyPageResponseDTO(page, size, resultPage.getTotal(), Collections.emptyList());
    }

    Set<Long> userIds = new HashSet<>();
    for (CommentEntity reply : replies) {
      userIds.add(reply.getUserId());
      if (reply.getReplyToUserId() != null && reply.getReplyToUserId() > 0) {
        userIds.add(reply.getReplyToUserId());
      }
    }

    Map<Long, AuthorInfoDTO> authorMap = Collections.emptyMap();
    if (!userIds.isEmpty()) {
      List<UserEntity> userList = userMapper.selectBatchIds(userIds);
      authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
        .stream()
        .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));
    }

    List<CommentPageResponseDTO.ReplyItem> replyItems = new ArrayList<>();
    for (CommentEntity reply : replies) {
      AuthorInfoDTO replyAuthor = authorMap.get(reply.getUserId());
      AuthorInfoDTO replyToAuthor = reply.getReplyToUserId() == null ? null : authorMap.get(reply.getReplyToUserId());
      CommentPageResponseDTO.ReplyItem item = CommentConverter.toReplyItem(reply, replyAuthor, replyToAuthor);
      if (item != null) {
        replyItems.add(item);
      }
    }

    return CommentConverter.buildReplyPageResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      replyItems
    );
  }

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
