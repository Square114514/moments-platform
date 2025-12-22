package cn.szu.app.service.comment.impl;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetApiBlogsByIdCommentsTest {

  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;

  @InjectMocks
  CommentServiceImpl commentService;

  @Test
  void getComments_shouldReturnPage() {
    LocalDateTime t = LocalDateTime.of(2025, 12, 3, 12, 0);

    CommentEntity c = new CommentEntity();
    c.setCommentId(500L);
    c.setBlogId(9L);
    c.setUserId(1L);
    c.setContent("c1");
    c.setCommentTime(t);
    c.setStatus(1);
    c.setIsDeleted(0);

    Page<CommentEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(c));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(commentMapper.selectPage(any(Page.class), any())).thenReturn(page);

    UserEntity u = new UserEntity();
    u.setUserId(1L);
    u.setNickname("nick1");
    u.setAvatar("av1");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(u));

    CommentPageResponseDTO dto = commentService.getCommentsByBlogId(9L, 1, 10);

    assertEquals(1L, dto.getTotal());
    assertEquals(1, dto.getCommentList().size());

    CommentPageResponseDTO.CommentItem item = dto.getCommentList().get(0);
    assertEquals(500L, item.getCommentId());
    assertEquals("c1", item.getContent());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), item.getCommentTime());
    assertNotNull(item.getAuthor());
    assertEquals("nick1", item.getAuthor().getNickname());
  }
}
