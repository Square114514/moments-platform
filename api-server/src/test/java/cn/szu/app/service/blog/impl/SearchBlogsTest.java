package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.model.dto.blog.BlogSearchRequestDTO;
import cn.szu.app.model.dto.blog.BlogSearchResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.BlogStatsEntity;
import cn.szu.app.model.entity.MediaEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogStatsMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.config.UploadProperties;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SearchBlogsTest {

  @Mock
  private BlogMapper blogMapper;

  @Mock
  private UserMapper userMapper;

  @Mock
  private BlogStatsMapper blogStatsMapper;

  @Mock
  private BlogMediaMapper blogMediaMapper;

  @Mock
  private MediaMapper mediaMapper;

  @Mock
  private UploadProperties uploadProperties;

  @InjectMocks
  private BlogServiceImpl blogService;

  // 测试基础数据
  private BlogSearchRequestDTO baseRequest;
  private BlogEntity testBlog;
  private UserEntity testUser;
  private BlogStatsEntity testStats;
  private Page<BlogEntity> mockPage;

  @BeforeEach
  void setUp() {
    // 初始化请求参数
    baseRequest = new BlogSearchRequestDTO();
    baseRequest.setPage(1);
    baseRequest.setSize(10);
    baseRequest.setKeyword("测试");
    baseRequest.setSort("time");

    // 初始化测试博客实体
    testBlog = new BlogEntity();
    testBlog.setBlogId(1L);
    testBlog.setUserId(100L);
    testBlog.setContent("这是一篇测试博客，内容超过50字的话会被截取前50个字符展示，用于搜索结果的摘要显示11111111111111111111111111111111");
    testBlog.setPublishTime(LocalDateTime.now());
    testBlog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());
    testBlog.setStatus(BlogStatus.PUBLISHED);

    // 初始化测试用户
    testUser = new UserEntity();
    testUser.setUserId(100L);
    testUser.setNickname("测试用户");
    testUser.setAccount("test_user");

    // 初始化博客统计
    testStats = new BlogStatsEntity();
    testStats.setBlogId(1L);
    testStats.setLikeCount(10);
    testStats.setCommentCount(5);

    // 初始化分页对象
    mockPage = new Page<>(1, 10);
    mockPage.setRecords(Collections.singletonList(testBlog));
    mockPage.setTotal(1);
  }

  /**
   * 测试正常搜索场景
   */
  @Test
  void searchBlog_WithValidParams_HasData() {
    // 1. Mock 核心依赖
    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);
    when(userMapper.selectBatchIds(anySet())).thenReturn(Collections.singletonList(testUser));
    when(blogStatsMapper.selectBatchIds(anySet())).thenReturn(Collections.singletonList(testStats));
    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());

    // 2. 执行测试方法
    BlogSearchResponseDTO response = blogService.searchBlog(baseRequest);

    // 3. 断言核心业务逻辑
    assertNotNull(response);
    assertEquals(1, response.getPage());
    assertEquals(10, response.getSize());
    assertEquals(1, response.getTotal());
    assertEquals(1, response.getBlogList().size());

    // 断言博客核心信息（不验证格式化后的时间字符串，只验证时间非空）
    BlogSearchResponseDTO.BlogItem item = response.getBlogList().get(0);
    assertEquals(1L, item.getBlogId());
    // 验证内容截取逻辑
    assertEquals(testBlog.getContent().substring(0, 50), item.getContent());
    assertNotNull(item.getPublishTime()); // 只验证非空，不验证具体格式

    // 断言作者信息
    assertNotNull(item.getAuthor());
    assertEquals(100L, item.getAuthor().getUserId());
    assertEquals("测试用户", item.getAuthor().getNickname());

    // 断言统计信息
    assertEquals(10, item.getLikeCount());
    assertEquals(5, item.getCommentCount());

    // 验证依赖方法调用次数
    verify(blogMapper, times(1)).selectPage(any(Page.class), any());
    verify(userMapper, times(1)).selectBatchIds(Set.of(100L));
    verify(blogStatsMapper, times(1)).selectBatchIds(Set.of(1L));
  }

  /**
   * 测试分页参数修正
   */
  @Test
  void searchBlog_WithInvalidPageSize_AdjustParams() {
    // 1. 构造非法分页参数（page=0, size=0）
    BlogSearchRequestDTO invalidRequest = new BlogSearchRequestDTO();
    invalidRequest.setPage(0);
    invalidRequest.setSize(0);
    invalidRequest.setKeyword("测试");

    // 2. Mock 分页查询返回空（匹配所有Page对象）
    Page<BlogEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0);
    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 3. 第一次调用（page=0, size=0 → 修正为page=1, size=10）
    BlogSearchResponseDTO response1 = blogService.searchBlog(invalidRequest);
    // 断言第一次的分页参数修正
    assertEquals(1, response1.getPage());
    assertEquals(10, response1.getSize());
    assertEquals(0, response1.getTotal());
    assertTrue(response1.getBlogList().isEmpty());

    // 4. 修改参数为page=2, size=200 → 修正为page=2, size=10
    invalidRequest.setPage(2);
    invalidRequest.setSize(200);

    // 5. 第二次调用
    BlogSearchResponseDTO response2 = blogService.searchBlog(invalidRequest);
    // 断言第二次的分页参数修正
    assertEquals(2, response2.getPage());
    assertEquals(10, response2.getSize());
    assertEquals(0, response2.getTotal());
    assertTrue(response2.getBlogList().isEmpty());

    // 验证第一次调用的参数（page=1, size=10）
    verify(blogMapper).selectPage(argThat(page ->
      page.getCurrent() == 1 && page.getSize() == 10
    ), any());

    // 验证第二次调用的参数（page=2, size=10）
    verify(blogMapper).selectPage(argThat(page ->
      page.getCurrent() == 2 && page.getSize() == 10
    ), any());

    verify(blogMapper, times(2)).selectPage(any(Page.class), any());
  }

  /**
   * 测试无搜索结果场景
   */
  @Test
  void searchBlog_WithNoData_ReturnEmpty() {
    // 1. Mock 空结果
    Page<BlogEntity> emptyPage = new Page<>(1, 10);
    emptyPage.setRecords(Collections.emptyList());
    emptyPage.setTotal(0);
    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(emptyPage);

    // 2. 执行方法
    BlogSearchResponseDTO response = blogService.searchBlog(baseRequest);

    // 3. 断言空结果
    assertNotNull(response);
    assertEquals(1, response.getPage());
    assertEquals(10, response.getSize());
    assertEquals(0, response.getTotal());
    assertTrue(response.getBlogList().isEmpty());

    // 验证无关联查询
    verify(userMapper, never()).selectBatchIds(any());
    verify(blogStatsMapper, never()).selectBatchIds(any());
    verify(blogMediaMapper, never()).selectList(any());
  }

  /**
   * 测试媒体资源关联场景：只验证媒体列表的存在性，不验证URL格式
   */
  @Test
  void searchBlog_WithMediaResources_ReturnMediaList() {
    // 1. Mock 媒体相关数据
    when(blogMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);
    when(userMapper.selectBatchIds(anySet())).thenReturn(Collections.singletonList(testUser));
    when(blogStatsMapper.selectBatchIds(anySet())).thenReturn(Collections.singletonList(testStats));

    // Mock 媒体关联关系
    BlogMediaEntity blogMedia = new BlogMediaEntity();
    blogMedia.setBlogId(1L);
    blogMedia.setMediaId(200L);
    when(blogMediaMapper.selectList(any())).thenReturn(Collections.singletonList(blogMedia));

    // Mock 媒体实体
    MediaEntity media = new MediaEntity();
    media.setMediaId(200L);
    media.setMediaType(MediaTypeEnum.IMAGE);
    media.setMediaPath("/test/path.jpg");
    media.setPreviewPath("/test/preview.jpg");
    media.setWidth(100);
    media.setHeight(200);
    media.setDuration(0);
    when(mediaMapper.selectBatchIds(anySet())).thenReturn(Collections.singletonList(media));

    // 2. 执行方法
    BlogSearchResponseDTO response = blogService.searchBlog(baseRequest);

    // 3. 断言媒体信息（只验证核心字段，不验证URL）
    BlogSearchResponseDTO.BlogItem item = response.getBlogList().get(0);
    assertFalse(item.getMediaList().isEmpty());
    BlogSearchResponseDTO.MediaInfoDTO mediaInfo = item.getMediaList().get(0);
    assertNotNull(mediaInfo.getUrl()); // 只验证URL非空，不验证具体值
    assertNotNull(mediaInfo.getPreviewUrl());
    assertEquals(100, mediaInfo.getWidth());
    assertEquals(200, mediaInfo.getHeight());
  }
}
