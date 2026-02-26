package cn.szu.app.service.comment.impl;

import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostApiBlogsByIdCommentsTest {

  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock BlogMapper blogMapper;

  @InjectMocks
  CommentServiceImpl commentService;

  @Test
  void addComment_shouldReturnCreateResponse() {
    // mock insert: 回填自增 commentId
    doAnswer(inv -> {
      CommentEntity e = inv.getArgument(0);
      e.setCommentId(1001L);
      return 1;
    }).when(commentMapper).insert(any(CommentEntity.class));

    UserEntity u = new UserEntity();
    u.setUserId(7L);
    u.setNickname("u7");
    u.setAvatar("av7");
    when(userMapper.selectById(7L)).thenReturn(u);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(55L);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    when(blogMapper.selectById(55L)).thenReturn(blog);

    CommentCreateResponseDTO dto = commentService.addComment(55L, 7L, "hi", 0L, null);

    assertNotNull(dto);
    assertEquals(1001L, dto.getCommentId());
    assertEquals(55L, dto.getBlogId());
    assertEquals("hi", dto.getContent());
    assertEquals(0L, dto.getParentId());
    assertNotNull(dto.getAuthor());
    assertEquals("u7", dto.getAuthor().getNickname());
  }
}
