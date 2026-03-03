package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogBoardResponseDTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
class GetApiBlogsTest {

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
  void getBlogBoard_shouldReturnPageWithItems() {
    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 11, 0);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(101L);
    blog.setUserId(1L);
    blog.setContent("hello");
    blog.setPublishTime(t);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0);

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    // images: blog_media -> media
    BlogMediaEntity bm = new BlogMediaEntity();
    bm.setBlogId(101L);
    bm.setMediaId(501L);
    bm.setSortOrder(1);
    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm));

    MediaEntity media = new MediaEntity();
    media.setMediaId(501L);
    media.setMediaPath("img-url");
    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(media));

    // author
    UserEntity user = new UserEntity();
    user.setUserId(1L);
    user.setNickname("nick1");
    user.setAvatar("av1");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));

    // comment count group by
    when(commentMapper.selectMaps(any())).thenReturn(List.of(Map.of("blogId", 101L, "cnt", 3)));

    BlogStatsEntity stats = new BlogStatsEntity();
    stats.setBlogId(101L);
    stats.setLikeCount(5);
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(List.of(stats));

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseDTO dto = blogService.getBlogBoard(1, 10, "time", null);

    assertEquals(1L, dto.getTotal());
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseDTO.BlogItem item = dto.getBlogList().get(0);
    assertEquals(101L, item.getBlogId());
    assertEquals("hello", item.getContent());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), item.getPublishTime());
    assertEquals(3, item.getCommentCount());
    assertEquals(List.of("http://localhost:8080/uploads/img-url"), item.getImages());
    assertNotNull(item.getAuthor());
    assertEquals("nick1", item.getAuthor().getNickname());
  }
}
