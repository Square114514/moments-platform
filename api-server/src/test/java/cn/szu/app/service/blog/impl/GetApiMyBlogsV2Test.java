package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.MyBlogResponseV2DTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.BlogStatsEntity;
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
  @Mock BlogStatsMapper blogStatsMapper;

  @InjectMocks
  BlogServiceImpl blogService;

  @Test
  void getMyBlogsV2_shouldReturnEmpty_whenNoBlogs() {
    // 测试说明
    // selectPage 返回空 records 时直接返回空 blogList
    // 不应继续查询 media 评论 或触发 url 拼接相关依赖

    long userId = 100L;
    int page = 1, size = 10;

    Page<BlogEntity> emptyPage = new Page<>(page, size);
    emptyPage.setTotal(0);
    emptyPage.setRecords(Collections.emptyList());

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(page, resp.getPage());
    assertEquals(size, resp.getSize());
    assertEquals(0L, resp.getTotal());
    assertNotNull(resp.getBlogList());
    assertTrue(resp.getBlogList().isEmpty());

    verify(blogMapper, times(1)).selectPage(any(Page.class), any());
    verifyNoInteractions(blogMediaMapper, mediaMapper, commentMapper, userMapper, uploadProperties);
  }

  @Test
  void getMyBlogsV2_shouldReturnBlogsWithMediaAndCommentCount() {
    // 测试说明
    // 正常分页返回两条博客
    // 能返回评论数和媒体列表并正确生成 url 与 previewUrl
    // video 保留 duration image 不强制校验 duration

    long userId = 100L;
    int page = 1, size = 10;

    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("public/");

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
    resultPage.setRecords(List.of(b2, b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    BlogMediaEntity bm21 = new BlogMediaEntity();
    bm21.setBlogId(2L);
    bm21.setMediaId(21L);
    bm21.setSortOrder(1);

    BlogMediaEntity bm11 = new BlogMediaEntity();
    bm11.setBlogId(1L);
    bm11.setMediaId(11L);
    bm11.setSortOrder(1);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm21, bm11));

    MediaEntity m21 = new MediaEntity();
    m21.setMediaId(21L);
    m21.setMediaType(MediaTypeEnum.IMAGE);
    m21.setMediaPath("img/21.png");
    m21.setPreviewPath("img/21_preview.png");
    m21.setWidth(100);
    m21.setHeight(200);

    MediaEntity m11 = new MediaEntity();
    m11.setMediaId(11L);
    m11.setMediaType(MediaTypeEnum.VIDEO);
    m11.setMediaPath("video/11.mp4");
    m11.setPreviewPath("video/11_preview.jpg");
    m11.setWidth(1920);
    m11.setHeight(1080);
    m11.setDuration(30);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(m21, m11));

    Map<String, Object> row1 = new HashMap<>();
    row1.put("blogId", 1L);
    row1.put("cnt", 3);

    Map<String, Object> row2 = new HashMap<>();
    row2.put("blogId", 2L);
    row2.put("cnt", 0);

    when(commentMapper.selectMaps(any())).thenReturn(List.of(row1, row2));

    BlogStatsEntity stats1 = new BlogStatsEntity();
    stats1.setBlogId(1L);
    stats1.setLikeCount(7);
    BlogStatsEntity stats2 = new BlogStatsEntity();
    stats2.setBlogId(2L);
    stats2.setLikeCount(3);
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(List.of(stats1, stats2));

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(1, resp.getPage());
    assertEquals(10, resp.getSize());
    assertEquals(2L, resp.getTotal());
    assertNotNull(resp.getBlogList());
    assertEquals(2, resp.getBlogList().size());

    MyBlogResponseV2DTO.BlogItem item0 = resp.getBlogList().get(0);
    assertEquals(2L, item0.getBlogId());
    assertEquals("world", item0.getContent());
    assertEquals(0, item0.getCommentCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(b2.getPublishTime()), item0.getPublishTime());
    assertNotNull(item0.getMediaList());
    assertEquals(1, item0.getMediaList().size());
    assertEquals("image", item0.getMediaList().get(0).getMediaType());
    assertTrue(item0.getMediaList().get(0).getUrl().contains("21.png"));
    assertNotNull(item0.getMediaList().get(0).getPreviewUrl());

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

    verify(blogMapper, times(1)).selectPage(any(Page.class), any());
    verify(blogMediaMapper, times(1)).selectList(any());
    verify(mediaMapper, times(1)).selectBatchIds(anyCollection());
    verify(commentMapper, times(1)).selectMaps(any());
  }

  @Test
  void getMyBlogsV2_shouldTruncateContentAndAppendEllipsis_whenLongerThan50() {
    // 测试说明
    // content 超过 50 时只截断前 50 并追加省略号
    // 不做 trim 不处理首尾空格

    long userId = 100L;
    int page = 1, size = 10;

    String longContent = "  01234567890123456789012345678901234567890123456789XYZ";
    assertTrue(longContent.length() > 50);

    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(10L);
    b1.setUserId(userId);
    b1.setContent(longContent);
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 14, 0, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(1);
    resultPage.setRecords(List.of(b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());
    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(1, resp.getBlogList().size());

    MyBlogResponseV2DTO.BlogItem item = resp.getBlogList().get(0);
    assertEquals(longContent.substring(0, 50) + "...", item.getContent());
    assertTrue(item.getContent().startsWith("  "));
    assertEquals(53, item.getContent().length());

    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getMyBlogsV2_shouldFilterNonImageVideoMedia() {
    // 测试说明
    // media 中出现 audio 时应被过滤
    // 只保留 image 或 video

    long userId = 100L;
    int page = 1, size = 10;

    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("public/");

    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(20L);
    b1.setUserId(userId);
    b1.setContent("post");
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 15, 0, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(1);
    resultPage.setRecords(List.of(b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    BlogMediaEntity bm1 = new BlogMediaEntity();
    bm1.setBlogId(20L);
    bm1.setMediaId(201L);
    bm1.setSortOrder(1);

    BlogMediaEntity bm2 = new BlogMediaEntity();
    bm2.setBlogId(20L);
    bm2.setMediaId(202L);
    bm2.setSortOrder(2);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm1, bm2));

    MediaEntity audio = new MediaEntity();
    audio.setMediaId(201L);
    audio.setMediaType(MediaTypeEnum.AUDIO);
    audio.setMediaPath("a.mp3");

    MediaEntity img = new MediaEntity();
    img.setMediaId(202L);
    img.setMediaType(MediaTypeEnum.IMAGE);
    img.setMediaPath("img/202.png");
    img.setPreviewPath("img/202_preview.png");
    img.setWidth(10);
    img.setHeight(20);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(audio, img));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(1, resp.getBlogList().size());

    MyBlogResponseV2DTO.BlogItem item = resp.getBlogList().get(0);
    assertNotNull(item.getMediaList());
    assertEquals(1, item.getMediaList().size());
    assertEquals("image", item.getMediaList().get(0).getMediaType());
    assertTrue(item.getMediaList().get(0).getUrl().contains("202.png"));
  }

  @Test
  void getMyBlogsV2_shouldUseDefaultCommentCountZero_whenMissingInSelectMaps() {
    // 测试说明
    // selectMaps 缺失某个 blogId 时该 blog 的 commentCount 默认是 0

    long userId = 100L;
    int page = 1, size = 10;

    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(30L);
    b1.setUserId(userId);
    b1.setContent("a");
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 16, 0, 0));

    BlogEntity b2 = new BlogEntity();
    b2.setBlogId(31L);
    b2.setUserId(userId);
    b2.setContent("b");
    b2.setPublishTime(LocalDateTime.of(2025, 12, 16, 16, 1, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(2);
    resultPage.setRecords(List.of(b2, b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    Map<String, Object> row = new HashMap<>();
    row.put("blogId", 30L);
    row.put("cnt", 5);
    when(commentMapper.selectMaps(any())).thenReturn(List.of(row));

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(2, resp.getBlogList().size());

    MyBlogResponseV2DTO.BlogItem itemB2 = resp.getBlogList().stream()
      .filter(x -> Objects.equals(x.getBlogId(), 31L))
      .findFirst().orElseThrow();

    MyBlogResponseV2DTO.BlogItem itemB1 = resp.getBlogList().stream()
      .filter(x -> Objects.equals(x.getBlogId(), 30L))
      .findFirst().orElseThrow();

    assertEquals(0, itemB2.getCommentCount());
    assertEquals(5, itemB1.getCommentCount());

    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getMyBlogsV2_shouldReturnEmptyMediaList_whenNoBlogMedia() {
    // 测试说明
    // blogMediaMapper 返回空时 mediaList 应为空
    // 不应调用 mediaMapper.selectBatchIds

    long userId = 100L;
    int page = 1, size = 10;

    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(40L);
    b1.setUserId(userId);
    b1.setContent("no media");
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 17, 0, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(1);
    resultPage.setRecords(List.of(b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());
    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "time");

    assertNotNull(resp);
    assertEquals(1, resp.getBlogList().size());

    MyBlogResponseV2DTO.BlogItem item = resp.getBlogList().get(0);
    assertNotNull(item.getMediaList());
    assertTrue(item.getMediaList().isEmpty());

    verify(mediaMapper, never()).selectBatchIds(anyCollection());
    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getMyBlogsV2_shouldWork_whenSortNotTime() {
    // 测试说明
    // sort 不是 time 时不要求排序
    // 能正常返回 items 并且不影响其他字段

    long userId = 100L;
    int page = 1, size = 10;

    BlogEntity b1 = new BlogEntity();
    b1.setBlogId(50L);
    b1.setUserId(userId);
    b1.setContent("content");
    b1.setPublishTime(LocalDateTime.of(2025, 12, 16, 18, 0, 0));

    Page<BlogEntity> resultPage = new Page<>(page, size);
    resultPage.setTotal(1);
    resultPage.setRecords(List.of(b1));

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(resultPage);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());
    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    MyBlogResponseV2DTO resp = blogService.getMyBlogsV2(userId, page, size, "xxx");

    assertNotNull(resp);
    assertEquals(1, resp.getBlogList().size());
    assertEquals(50L, resp.getBlogList().get(0).getBlogId());
    assertEquals("content", resp.getBlogList().get(0).getContent());

    verifyNoInteractions(uploadProperties);
  }
}
