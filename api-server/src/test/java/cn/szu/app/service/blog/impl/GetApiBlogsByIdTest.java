package cn.szu.app.service.blog.impl;

import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogDetailResponseDTO;
import cn.szu.app.model.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GetApiBlogsByIdTest {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;
  @Mock UploadProperties uploadProperties;
  @Mock BlogStatsMapper blogStatsMapper;
  @Mock LikeRecordMapper likeRecordMapper;

  @InjectMocks
  BlogServiceImpl blogService;

  @Test
  void getBlogDetail_shouldReturnDetail() {
    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 11, 0);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(301L);
    blog.setUserId(10L);
    blog.setContent("detail");
    blog.setPublishTime(t);
    blog.setIsDeleted(0);

    when(blogMapper.selectById(301L)).thenReturn(blog);

    UserEntity user = new UserEntity();
    user.setUserId(10L);
    user.setNickname("author");
    user.setAvatar("ava");
    when(userMapper.selectById(10L)).thenReturn(user);

    when(commentMapper.selectCount(any())).thenReturn(7L);

    BlogMediaEntity bm = new BlogMediaEntity();
    bm.setBlogId(301L);
    bm.setMediaId(700L);
    bm.setSortOrder(1);
    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm));

    MediaEntity media = new MediaEntity();
    media.setMediaId(700L);
    media.setMediaPath("img-url");
    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(media));

    BlogStatsEntity stats = new BlogStatsEntity();
    stats.setBlogId(301L);
    stats.setLikeCount(10);
    when(blogStatsMapper.selectById(301L)).thenReturn(stats);

    when(likeRecordMapper.selectCount(any())).thenReturn(0L);

    BlogDetailResponseDTO dto = blogService.getBlogDetail(301L, null);

    assertNotNull(dto);
    assertEquals(301L, dto.getBlogId());
    assertEquals("detail", dto.getContent());
    assertEquals(7, dto.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), dto.getPublishTime());
    assertEquals(List.of("http://localhost:8080/uploads/img-url"), dto.getImages());
    assertNotNull(dto.getAuthor());
    assertEquals("author", dto.getAuthor().getNickname());
  }
}
