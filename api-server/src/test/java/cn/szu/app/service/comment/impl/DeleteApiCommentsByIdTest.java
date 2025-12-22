package cn.szu.app.service.comment.impl;

import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.entity.CommentEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteApiCommentsByIdServiceTest {

  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;

  @InjectMocks
  CommentServiceImpl commentService;

  @Test
  void deleteComment_owner_shouldReturnTrue() {
    CommentEntity e = new CommentEntity();
    e.setCommentId(900L);
    e.setUserId(3L);
    e.setIsDeleted(0);

    when(commentMapper.selectById(900L)).thenReturn(e);
    when(commentMapper.updateById(any(CommentEntity.class))).thenReturn(1);

    assertTrue(commentService.deleteComment(900L, 3L));
  }
}
