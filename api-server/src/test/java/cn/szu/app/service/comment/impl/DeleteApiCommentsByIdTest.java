package cn.szu.app.service.comment.impl;

import cn.szu.app.common.enums.CommentStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.entity.CommentEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteApiCommentsByIdServiceTest {

  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;

  @InjectMocks
  CommentServiceImpl commentService;

  @Test
  void deleteComment_owner_shouldReturnTrueAndUpdateFields() {
    CommentEntity e = new CommentEntity();
    e.setCommentId(900L);
    e.setUserId(3L);
    e.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    e.setStatus(CommentStatus.ENABLED.getCode());

    when(commentMapper.selectById(900L)).thenReturn(e);
    when(commentMapper.updateById(Mockito.<CommentEntity>any())).thenReturn(1);

    assertTrue(commentService.deleteComment(900L, 3L));

    ArgumentCaptor<CommentEntity> captor = ArgumentCaptor.forClass(CommentEntity.class);
    verify(commentMapper).updateById(captor.capture());
    CommentEntity updated = captor.getValue();
    assertEquals(DeleteFlag.DELETED.getCode(), updated.getIsDeleted());
    assertEquals(CommentStatus.DISABLED.getCode(), updated.getStatus());
    assertNotNull(updated.getUpdateTime());
  }

  @Test
  void deleteComment_notOwner_shouldReturnFalse() {
    CommentEntity e = new CommentEntity();
    e.setCommentId(901L);
    e.setUserId(3L);
    e.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    e.setStatus(CommentStatus.ENABLED.getCode());

    when(commentMapper.selectById(901L)).thenReturn(e);

    assertFalse(commentService.deleteComment(901L, 4L));
    verify(commentMapper, never()).updateById(Mockito.<CommentEntity>any());
  }

  @Test
  void deleteComment_alreadyDeleted_shouldReturnFalse() {
    CommentEntity e = new CommentEntity();
    e.setCommentId(902L);
    e.setUserId(3L);
    e.setIsDeleted(DeleteFlag.DELETED.getCode());
    e.setStatus(CommentStatus.DISABLED.getCode());

    when(commentMapper.selectById(902L)).thenReturn(e);

    assertFalse(commentService.deleteComment(902L, 3L));
    verify(commentMapper, never()).updateById(Mockito.<CommentEntity>any());
  }

  @Test
  void deleteComment_commentNotExist_shouldReturnFalse() {
    when(commentMapper.selectById(903L)).thenReturn(null);

    assertFalse(commentService.deleteComment(903L, 1L));
    verify(commentMapper, never()).updateById(Mockito.<CommentEntity>any());
  }

  @Test
  void deleteComment_updatesTimestamp() {
    CommentEntity e = new CommentEntity();
    e.setCommentId(904L);
    e.setUserId(5L);
    e.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    e.setStatus(CommentStatus.ENABLED.getCode());

    when(commentMapper.selectById(904L)).thenReturn(e);
    when(commentMapper.updateById(Mockito.<CommentEntity>any())).thenReturn(1);

    LocalDateTime before = LocalDateTime.now();
    assertTrue(commentService.deleteComment(904L, 5L));
    ArgumentCaptor<CommentEntity> captor = ArgumentCaptor.forClass(CommentEntity.class);
    verify(commentMapper).updateById(captor.capture());
    assertTrue(captor.getValue().getUpdateTime().isAfter(before) || captor.getValue().getUpdateTime().isEqual(before));
  }
}
