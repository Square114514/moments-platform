package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogBoardResponseV2DTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
class GetApiBlogsV2Test {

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
  void getBlogBoardV2_shouldReturnPageWithItems() {
    // 测试说明
    // 正常分页返回一条博客
    // 返回值包含 author commentCount mediaList
    // mediaList 中 url previewUrl width height 等字段正确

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

    BlogMediaEntity bm = new BlogMediaEntity();
    bm.setBlogId(101L);
    bm.setMediaId(501L);
    bm.setSortOrder(1);
    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm));

    MediaEntity media = new MediaEntity();
    media.setMediaId(501L);
    media.setMediaPath("img-url");
    media.setPreviewPath("img-preview-url");
    media.setMediaType(MediaTypeEnum.IMAGE);
    media.setWidth(100);
    media.setHeight(200);
    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(media));

    UserEntity user = new UserEntity();
    user.setUserId(1L);
    user.setNickname("nick1");
    user.setAvatar("av1");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));

    when(commentMapper.selectMaps(any())).thenReturn(List.of(Map.of("blogId", 101L, "cnt", 3)));

    BlogStatsEntity stats = new BlogStatsEntity();
    stats.setBlogId(101L);
    stats.setLikeCount(5);
    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(List.of(stats));

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertEquals(1L, dto.getTotal());
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);
    assertEquals(101L, item.getBlogId());
    assertEquals("hello", item.getContent());
    assertEquals(DateFormatUtils.formatLocalDateTime(t), item.getPublishTime());
    assertEquals(3, item.getCommentCount());

    assertNotNull(item.getAuthor());
    assertEquals("nick1", item.getAuthor().getNickname());

    assertNotNull(item.getMediaList());
    assertEquals(1, item.getMediaList().size());

    BlogBoardResponseV2DTO.MediaItem m0 = item.getMediaList().get(0);
    assertEquals("image", m0.getMediaType());
    assertEquals("http://localhost:8080/uploads/img-url", m0.getUrl());
    assertEquals("http://localhost:8080/uploads/img-preview-url", m0.getPreviewUrl());
    assertEquals(100, m0.getWidth());
    assertEquals(200, m0.getHeight());
    assertNull(m0.getDuration());
  }

  @Test
  void getBlogBoardV2_shouldFilterNonImageVideoMedia() {
    // 测试说明
    // mediaMapper 返回 audio 和 video
    // 最终 mediaList 只保留 video

    when(uploadProperties.getBaseUrl()).thenReturn("http://localhost:8080/");
    when(uploadProperties.getPublicPrefix()).thenReturn("uploads");

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(201L);
    blog.setUserId(2L);
    blog.setContent("post");
    blog.setPublishTime(LocalDateTime.of(2025, 12, 2, 12, 0));
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0);

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    BlogMediaEntity bm1 = new BlogMediaEntity();
    bm1.setBlogId(201L);
    bm1.setMediaId(601L);
    bm1.setSortOrder(1);

    BlogMediaEntity bm2 = new BlogMediaEntity();
    bm2.setBlogId(201L);
    bm2.setMediaId(602L);
    bm2.setSortOrder(2);

    when(blogMediaMapper.selectList(any())).thenReturn(List.of(bm1, bm2));

    MediaEntity audio = new MediaEntity();
    audio.setMediaId(601L);
    audio.setMediaType(MediaTypeEnum.AUDIO);
    audio.setMediaPath("a.mp3");

    MediaEntity video = new MediaEntity();
    video.setMediaId(602L);
    video.setMediaType(MediaTypeEnum.VIDEO);
    video.setMediaPath("v.mp4");
    video.setPreviewPath("v.jpg");
    video.setDuration(12);

    when(mediaMapper.selectBatchIds(anyCollection())).thenReturn(List.of(audio, video));

    UserEntity user = new UserEntity();
    user.setUserId(2L);
    user.setNickname("nick2");
    user.setAvatar("av2");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertEquals(1, dto.getBlogList().size());
    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);

    assertNotNull(item.getMediaList());
    assertEquals(1, item.getMediaList().size());
    assertEquals("video", item.getMediaList().get(0).getMediaType());
    assertEquals("http://localhost:8080/uploads/v.mp4", item.getMediaList().get(0).getUrl());
    assertEquals("http://localhost:8080/uploads/v.jpg", item.getMediaList().get(0).getPreviewUrl());
    assertEquals(12, item.getMediaList().get(0).getDuration());
  }

  @Test
  void getBlogBoardV2_shouldReturnEmpty_whenPageRecordsEmpty() {
    // 测试说明
    // 分页查询返回空 records 时直接返回空列表
    // 不应继续查询作者 评论 媒体

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(Collections.emptyList());
    page.setTotal(0);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertNotNull(dto);
    assertEquals(0L, dto.getTotal());
    assertNotNull(dto.getBlogList());
    assertEquals(0, dto.getBlogList().size());

    verify(blogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    verifyNoInteractions(userMapper, commentMapper, blogMediaMapper, mediaMapper, uploadProperties, blogStatsMapper, likeRecordMapper);
  }

  @Test
  void getBlogBoardV2_shouldTruncateContentAndAppendEllipsis_whenLongerThan50() {
    // 测试说明
    // 返回 item 内容超过 50 时应截断前 50 并追加省略号
    // 不做首位空格处理

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 13, 0);

    String longContent = "  01234567890123456789012345678901234567890123456789XYZ";
    assertTrue(longContent.length() > 50);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(301L);
    blog.setUserId(3L);
    blog.setContent(longContent);
    blog.setPublishTime(t);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    UserEntity user3 = new UserEntity();
    user3.setUserId(3L);
    user3.setNickname("nick3");
    user3.setAvatar("av3");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user3));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertNotNull(dto);
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);
    assertNotNull(item.getContent());
    assertEquals(longContent.substring(0, 50) + "...", item.getContent());
    assertTrue(item.getContent().startsWith("  "));
    assertEquals(53, item.getContent().length());

    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getBlogBoardV2_shouldNotModifyContent_whenNullOrShort() {
    // 测试说明
    // item 内容为 null 时不处理
    // item 内容长度不超过 50 时不处理

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 14, 0);

    BlogEntity blog1 = new BlogEntity();
    blog1.setBlogId(401L);
    blog1.setUserId(4L);
    blog1.setContent(null);
    blog1.setPublishTime(t);
    blog1.setStatus(BlogStatus.PUBLISHED);
    blog1.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    BlogEntity blog2 = new BlogEntity();
    blog2.setBlogId(402L);
    blog2.setUserId(5L);
    blog2.setContent("short content");
    blog2.setPublishTime(t);
    blog2.setStatus(BlogStatus.PUBLISHED);
    blog2.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog1, blog2));
    page.setTotal(2);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    UserEntity user4 = new UserEntity();
    user4.setUserId(4L);
    user4.setNickname("n4");
    UserEntity user5 = new UserEntity();
    user5.setUserId(5L);
    user5.setNickname("n5");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user4, user5));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertNotNull(dto);
    assertEquals(2, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item1 = dto.getBlogList().stream()
      .filter(x -> Objects.equals(x.getBlogId(), 401L))
      .findFirst().orElseThrow();

    BlogBoardResponseV2DTO.BlogItem item2 = dto.getBlogList().stream()
      .filter(x -> Objects.equals(x.getBlogId(), 402L))
      .findFirst().orElseThrow();

    assertNull(item1.getContent());
    assertEquals("short content", item2.getContent());

    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getBlogBoardV2_shouldUseDefaultCommentCountZero_whenSelectMapsEmpty() {
    // 测试说明
    // commentMapper.selectMaps 返回空时所有博客 commentCount 默认是 0

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 15, 0);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(501L);
    blog.setUserId(6L);
    blog.setContent("hello");
    blog.setPublishTime(t);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    UserEntity user6 = new UserEntity();
    user6.setUserId(6L);
    user6.setNickname("nick6");
    user6.setAvatar("av6");
    when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user6));

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertNotNull(dto);
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);
    assertEquals(0, item.getCommentCount());

    verifyNoInteractions(uploadProperties);
  }

  @Test
  void getBlogBoardV2_shouldAllowNullAuthor_whenUserBatchReturnsNull() {
    // 测试说明
    // userMapper.selectBatchIds 返回 null 时 author 允许为 null
    // 仍然返回 item 并且不会抛异常

    LocalDateTime t = LocalDateTime.of(2025, 12, 2, 16, 0);

    BlogEntity blog = new BlogEntity();
    blog.setBlogId(601L);
    blog.setUserId(7L);
    blog.setContent("hello");
    blog.setPublishTime(t);
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    Page<BlogEntity> page = new Page<>(1, 10);
    page.setRecords(List.of(blog));
    page.setTotal(1);
    page.setCurrent(1);
    page.setSize(10);

    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(page);

    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    when(userMapper.selectBatchIds(anyCollection())).thenReturn(null);

    when(commentMapper.selectMaps(any())).thenReturn(Collections.emptyList());

    when(blogStatsMapper.selectBatchIds(anyCollection())).thenReturn(Collections.emptyList());

    when(likeRecordMapper.selectList(any())).thenReturn(Collections.emptyList());

    BlogBoardResponseV2DTO dto = blogService.getBlogBoardV2(1, 10, "time", null);

    assertNotNull(dto);
    assertEquals(1, dto.getBlogList().size());

    BlogBoardResponseV2DTO.BlogItem item = dto.getBlogList().get(0);
    assertNull(item.getAuthor());

    verifyNoInteractions(uploadProperties);
  }
}
