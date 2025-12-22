package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.MyBlogResponseV2DTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.MediaEntity;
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
class GetApiMyBlogsV2Test {

  @Mock BlogMapper blogMapper;
  @Mock CommentMapper commentMapper;
  @Mock UserMapper userMapper;
  @Mock MediaMapper mediaMapper;
  @Mock BlogMediaMapper blogMediaMapper;
  @Mock UploadProperties uploadProperties;

  @InjectMocks
  BlogServiceImpl blogService;

  @Test
  void getMyBlogsV2_shouldReturnEmpty_whenNoBlogs() {
    // given
    long userId = 100L;
    int page = 1, size = 10;

    Page<BlogEntity> emptyPage = new Page<>(page, size);
    emptyPage.setTotal(0);
    emptyPage.setRecords(Collections.emptyList());

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // when
    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    // then
    assertNotNull(resp);
    assertEquals(page, resp.getPage());
    assertEquals(size, resp.getSize());
    assertEquals(0L, resp.getTotal());
    assertNotNull(resp.getBlogList());
    assertTrue(resp.getBlogList().isEmpty());

    // verify：只需要查 blog
    verify(blogMapper, times(1)).selectPage(any(Page.class), any());
    verifyNoInteractions(blogMediaMapper, mediaMapper, commentMapper);
  }

  @Test
  void getMyBlogsV2_shouldReturnBlogsWithMediaAndCommentCount() {
    // given
    long userId = 100L;
    int page = 1, size = 10;

    // stub uploadProperties for UrlGenerator.makeResourseUrl(...)
    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("public/");

    // mock blog page
    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(1L);
    b1.setUserId(userId);
    b1.setContent("hello");
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 12, 0, 0));

    BlogEntity b2 = new BlogEntity();
    b2.setBlogId(2L);
    b2.setUserId(userId);
    b2.setContent("world");
    b2.setPublishTime(LocalDateTime.of(2025, 12, 16, 13, 0, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(2);
    resultPage.setRecords(List.of(b2, b1)); // 模拟按 time desc

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    // blog_media
    BlogMediaEntity bm21 = new BlogMediaEntity();
    bm21.setBlogId(2L);
    bm21.setMediaId(21L);
    bm21.setSortOrder(1);

    BlogMediaEntity bm11 = new BlogMediaEntity();
    bm11.setBlogId(1L);
    bm11.setMediaId(11L);
    bm11.setSortOrder(1);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm21, bm11));

    // media entities
    MediaEntity m21 = new MediaEntity();
    m21.setMediaId(21L);
    m21.setMediaType(MediaTypeEnum.IMAGE);
    m21.setMediaPath("img/21.png");
    m21.setPreviewPath("img/21_preview.png");
    m21.setWidth(100);
    m21.setHeight(200);
    m21.setDuration(0);

    MediaEntity m11 = new MediaEntity();
    m11.setMediaId(11L);
    m11.setMediaType(MediaTypeEnum.VIDEO);
    m11.setMediaPath("video/11.mp4");
    m11.setPreviewPath("video/11_preview.jpg");
    m11.setWidth(1920);
    m11.setHeight(1080);
    m11.setDuration(30);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(m21, m11));

    // comment count selectMaps
    Map<String, Object> row1 = new HashMap<>();
    row1.put("blogId", 1L);
    row1.put("cnt", 3);

    Map<String, Object> row2 = new HashMap<>();
    row2.put("blogId", 2L);
    row2.put("cnt", 0);

    when(commentMapper.selectMaps(any())).thenReturn(List.of(row1, row2));

    // when
    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    // then
    assertNotNull(resp);
    assertEquals(1, resp.getPage());
    assertEquals(10, resp.getSize());
    assertEquals(2L, resp.getTotal());
    assertNotNull(resp.getBlogList());
    assertEquals(2, resp.getBlogList().size());

    // 第 1 条：b2
    MyBlogResponseV2DTO.BlogItem item0 = resp.getBlogList().get(0);
    assertEquals(2L, item0.getBlogId());
    assertEquals("world", item0.getContent());
    assertEquals(0, item0.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(b2.getPublishTime()), item0.getPublishTime());
    assertNotNull(item0.getMediaList());
    assertEquals(1, item0.getMediaList().size());
    assertEquals("image", item0.getMediaList().get(0).getMediaType()); // 依赖 BlogConverter.toBoardV2MediaType
    assertTrue(item0.getMediaList().get(0).getUrl().contains("21.png"));
    assertNotNull(item0.getMediaList().get(0).getPreviewUrl());

    // 第 2 条：b1
    MyBlogResponseV2DTO.BlogItem item1 = resp.getBlogList().get(1);
    assertEquals(1L, item1.getBlogId());
    assertEquals("hello", item1.getContent());
    assertEquals(3, item1.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(b1.getPublishTime()), item1.getPublishTime());
    assertNotNull(item1.getMediaList());
    assertEquals(1, item1.getMediaList().size());
    assertEquals("video", item1.getMediaList().get(0).getMediaType());
    assertTrue(item1.getMediaList().get(0).getUrl().contains("11.mp4"));
    assertNotNull(item1.getMediaList().get(0).getPreviewUrl());
    assertEquals(30, item1.getMediaList().get(0).getDuration());

    // verify interactions
    verify(blogMapper, times(1)).selectPage(any(Page.class), any());
    verify(blogMediaMapper, times(1)).selectList(any());
    verify(mediaMapper, times(1)).selectBatchIds(anyCollection());
    verify(commentMapper, times(1)).selectMaps(any());
  }
}
