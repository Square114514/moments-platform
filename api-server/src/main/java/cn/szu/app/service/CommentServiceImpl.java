package cn.szu.app.service;

import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.CommentConverter;
import cn.szu.app.model.dto.CommentDTO;
import cn.szu.app.model.dto.CommentPageDTO;
import cn.szu.app.model.dto.CommentUserDTO;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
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

  public CommentServiceImpl(CommentMapper commentMapper,
                            UserMapper userMapper) {
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
  }

  /** 新增评论 */
  @Override
  public CommentDTO addComment(Long blogId, Long userId, String content, Long parentId) {

    CommentEntity entity = new CommentEntity();
    entity.setBlogId(blogId);
    entity.setUserId(userId);
    entity.setContent(content);
    entity.setStatus(1);              // 1=启用
    entity.setIsDeleted(false);
    entity.setCommentTime(LocalDateTime.now());
    entity.setUpdatedTime(LocalDateTime.now());

    // 处理父评论 / 根评论
    if (parentId == null || parentId == 0L) {
      entity.setParentCommentId(null);
      entity.setRootCommentId(null);
    } else {
      entity.setParentCommentId(parentId);
      CommentEntity parent = commentMapper.selectById(parentId);
      if (parent != null && parent.getRootCommentId() != null) {
        // 父评论已经有 root，则复用
        entity.setRootCommentId(parent.getRootCommentId());
      } else {
        // 父评论就是根评论
        entity.setRootCommentId(parentId);
      }
    }

    // 插入数据库（自增 comment_id）
    commentMapper.insert(entity);

    // 构造用户信息
    UserEntity userEntity = userMapper.selectById(userId);
    CommentUserDTO userDTO = toCommentUserDTO(userEntity);

    // 转成 DTO 返回
    return CommentConverter.toCommentDTO(entity, userDTO);
  }

  /** 按 blogId 分页查询评论 */
  @Override
  public CommentPageDTO getCommentsByBlogId(Long blogId, int page, int size) {

    Page<CommentEntity> mpPage = new Page<>(page, size);

    LambdaQueryWrapper<CommentEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(CommentEntity::getBlogId, blogId)
      .eq(CommentEntity::getStatus, 1)       // 启用
      .eq(CommentEntity::getIsDeleted, 0)    // 未删除
      .orderByDesc(CommentEntity::getCommentTime);

    Page<CommentEntity> resultPage = commentMapper.selectPage(mpPage, wrapper);
    List<CommentEntity> records = resultPage.getRecords();

    if (records.isEmpty()) {
      CommentPageDTO dto = new CommentPageDTO();
      dto.setCommentList(Collections.emptyList());
      dto.setPage(page);
      dto.setSize(size);
      dto.setTotal(0L);
      return dto;
    }

    // 批量查用户信息
    Set<Long> userIds = records.stream()
      .map(CommentEntity::getUserId)
      .collect(Collectors.toSet());

    List<UserEntity> userList = userMapper.selectBatchIds(userIds);
    Map<Long, CommentUserDTO> userMap = userList.stream()
      .collect(Collectors.toMap(
        UserEntity::getUserId,
        this::toCommentUserDTO
      ));

    // entity -> dto
    List<CommentDTO> dtoList =
      CommentConverter.toCommentDTOList(records, userMap);

    CommentPageDTO pageDTO = new CommentPageDTO();
    pageDTO.setCommentList(dtoList);
    pageDTO.setPage((int) resultPage.getCurrent());
    pageDTO.setSize((int) resultPage.getSize());
    pageDTO.setTotal(resultPage.getTotal());
    return pageDTO;
  }

  /** 删除评论（只能删自己的，做软删） */
  @Override
  public boolean deleteComment(Long commentId, Long userId) {
    CommentEntity entity = commentMapper.selectById(commentId);
    if (entity == null) {
      return false;
    }
    // 只能删除自己的评论
    if (!Objects.equals(entity.getUserId(), userId)) {
      return false;
    }
    // 已删除直接视为失败 / 或视为成功都行，这里按失败处理
    if (Boolean.TRUE.equals(entity.getIsDeleted())) {
      return false;
    }

    entity.setIsDeleted(true);
    entity.setStatus(0);                 // 禁用
    entity.setUpdatedTime(LocalDateTime.now());
    int rows = commentMapper.updateById(entity);
    return rows > 0;
  }

  /** UserEntity -> CommentUserDTO */
  private CommentUserDTO toCommentUserDTO(UserEntity user) {
    if (user == null) {
      return null;
    }
    CommentUserDTO dto = new CommentUserDTO();
    dto.setUserId(user.getUserId());
    // 没有 nickname 字段就先用 account 当昵称
    dto.setNickname(user.getAccount());
    // 头像字段暂时不知道叫什么，先给 null，后面根据表结构再改
    dto.setAvatar(null);
    return dto;
  }
}
