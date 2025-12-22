package cn.szu.app.service.admin.impl;
import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.admin.AdminBlogDetailResponseDTO;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.MediaEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.model.converter.blog.BlogConverter;
import cn.szu.app.common.utils.UrlGenerator;
import cn.szu.app.config.UploadProperties;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.szu.app.common.enums.ErrorCode.PARAM_INVALID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceBlogDetailTest {

  @InjectMocks
  private AdminServiceImpl adminService;

  @Mock
  private BlogMapper blogMapper;

  @Mock
  private UserMapper userMapper;

  @Mock
  private CommentMapper commentMapper;

  @Mock
  private BlogMediaMapper blogMediaMapper;

  @Mock
  private MediaMapper mediaMapper;

  @Mock
  private BlogConverter blogConverter;

  @Mock
  private UrlGenerator urlGenerator;

  @Mock
  private UploadProperties uploadProperties;

  private Long validBlogId = 1001L;
  private Long invalidBlogId = -1L;
  private Long nonExistentBlogId = 9999L;
  private Long validUserId = 1L;
  private Long nonExistentUserId = 999L;
  private Long validMediaId = 5001L;
  private Long nonExistentMediaId = 5999L;

  private BlogEntity mockBlogEntity;
  private UserEntity mockUserEntity;
  private BlogMediaEntity mockBlogMediaEntity;
  private MediaEntity mockMediaEntity;

  @BeforeEach
  void setUp() {
    // 初始化博客实体
    mockBlogEntity = new BlogEntity();
    mockBlogEntity.setBlogId(validBlogId);
    mockBlogEntity.setUserId(validUserId);
    mockBlogEntity.setContent("测试博客内容");
    mockBlogEntity.setStatus(BlogStatus.PUBLISHED);
    mockBlogEntity.setPublishTime(LocalDateTime.of(2025, 1, 1, 12, 0));
    mockBlogEntity.setUpdateTime(LocalDateTime.of(2025, 1, 1, 13, 0));
    mockBlogEntity.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    // 初始化用户实体
    mockUserEntity = new UserEntity();
    mockUserEntity.setUserId(validUserId);
    mockUserEntity.setNickname("测试用户");
    mockUserEntity.setAccount("test_user");

    // 初始化博客媒体关联实体
    mockBlogMediaEntity = new BlogMediaEntity();
    mockBlogMediaEntity.setBlogId(validBlogId);
    mockBlogMediaEntity.setMediaId(validMediaId);
    mockBlogMediaEntity.setSortOrder(1);

    // 初始化媒体实体
    mockMediaEntity = new MediaEntity();
    mockMediaEntity.setMediaId(validMediaId);
    mockMediaEntity.setMediaPath("test/path/image.jpg");
    mockMediaEntity.setPreviewPath("test/path/preview.jpg");
    mockMediaEntity.setWidth(1080);
    mockMediaEntity.setHeight(720);
    mockMediaEntity.setDuration(0);
  }

  @Test
  void getBlogDetail_withInvalidBlogId_shouldThrowException() {
    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.getBlogDetail(invalidBlogId));
    assertEquals(PARAM_INVALID.getCode(), exception.getCode());
    verify(blogMapper, never()).selectById(anyLong());
  }

  @Test
  void getBlogDetail_withNonExistentBlogId_shouldThrowException() {
    // Mock行为
    when(blogMapper.selectById(nonExistentBlogId)).thenReturn(null);

    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.getBlogDetail(nonExistentBlogId));
    assertEquals(PARAM_INVALID.getCode(), exception.getCode());
    verify(blogMapper, times(1)).selectById(nonExistentBlogId);
  }

  @Test
  void getBlogDetail_withNonExistentUser_shouldThrowException() {
    // Mock行为
    when(blogMapper.selectById(validBlogId)).thenReturn(mockBlogEntity);
    when(userMapper.selectById(validUserId)).thenReturn(null);

    // 执行并验证异常
    BusinessException exception = assertThrows(BusinessException.class,
      () -> adminService.getBlogDetail(validBlogId));
    assertEquals(PARAM_INVALID.getCode(), exception.getCode());
    verify(userMapper, times(1)).selectById(validUserId);
  }

  @Test
  void getBlogDetail_withoutMedia_shouldReturnCorrectDTO() {
    // Mock行为
    when(blogMapper.selectById(validBlogId)).thenReturn(mockBlogEntity);
    when(userMapper.selectById(validUserId)).thenReturn(mockUserEntity);
    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());
    when(commentMapper.selectCount(any())).thenReturn(5L);

    // 执行方法
    AdminBlogDetailResponseDTO result = adminService.getBlogDetail(validBlogId);

    // 验证结果
    assertNotNull(result);
    assertEquals(validBlogId, result.getBlogId());
    assertEquals("测试博客内容", result.getContent());
    assertEquals(BlogStatus.PUBLISHED.name(), result.getStatus());
    assertEquals(5, result.getCommentCount());
    assertEquals(0, result.getLikeCount());
    assertEquals(DateFormatUtils.formatLocalDateTime(mockBlogEntity.getPublishTime()), result.getPublishTime());
    assertEquals(DateFormatUtils.formatLocalDateTime(mockBlogEntity.getUpdateTime()), result.getUpdatedTime());
    assertFalse(result.isDeleted());

    // 验证发布者信息
    AdminBlogPageResponseDTO.PublisherInfoDTO publisher = result.getPublisher();
    assertNotNull(publisher);
    assertEquals(validUserId, publisher.getUserId());
    assertEquals("测试用户", publisher.getNickname());
    assertEquals("test_user", publisher.getAccount());

    // 验证媒体列表为空
    assertNotNull(result.getMediaList());
    assertTrue(result.getMediaList().isEmpty());

    // 验证依赖调用
    verify(blogMediaMapper, times(1)).selectList(any());
    verify(mediaMapper, never()).selectBatchIds(any());
    verify(commentMapper, times(1)).selectCount(any());
  }

  @Test
  void getBlogDetail_withMedia_shouldReturnCorrectDTO() {
    // 准备数据
    List<BlogMediaEntity> blogMediaList = Collections.singletonList(mockBlogMediaEntity);
    List<MediaEntity> mediaList = Collections.singletonList(mockMediaEntity);

    // Mock行为
    when(blogMapper.selectById(validBlogId)).thenReturn(mockBlogEntity);
    when(userMapper.selectById(validUserId)).thenReturn(mockUserEntity);
    when(blogMediaMapper.selectList(any(QueryWrapper.class))).thenReturn(blogMediaList);
    when(mediaMapper.selectBatchIds(anySet())).thenReturn(mediaList);
    when(commentMapper.selectCount(any(QueryWrapper.class))).thenReturn(3L);

    // 执行方法
    AdminBlogDetailResponseDTO result = adminService.getBlogDetail(validBlogId);

    assertNotNull(result);
    assertNotNull(result.getMediaList());
    assertEquals(1, result.getMediaList().size());

    AdminBlogDetailResponseDTO.MediaInfoDTO mediaInfo = result.getMediaList().get(0);
    assertEquals(validMediaId, mediaInfo.getMediaId()); // 业务ID
    assertEquals("1080", mediaInfo.getWidth());        // 业务字段
    assertEquals("720", mediaInfo.getHeight());        // 业务字段
    assertEquals(0, mediaInfo.getDuration());          // 业务字段

    assertEquals(validBlogId, result.getBlogId());
    assertEquals("测试博客内容", result.getContent());
    assertEquals(validUserId, result.getPublisher().getUserId());
    assertEquals(3, result.getCommentCount());

    verify(blogMapper, times(1)).selectById(validBlogId);
    verify(userMapper, times(1)).selectById(validUserId);
    verify(mediaMapper, times(1)).selectBatchIds(anySet());
    verify(commentMapper, times(1)).selectCount(any(QueryWrapper.class));
  }

  @Test
  void getBlogDetail_withPartialInvalidMedia_shouldSkipInvalidMedia() {
    // 准备数据
    BlogMediaEntity invalidBlogMedia = new BlogMediaEntity();
    invalidBlogMedia.setBlogId(validBlogId);
    invalidBlogMedia.setMediaId(nonExistentMediaId);
    invalidBlogMedia.setSortOrder(2);

    List<BlogMediaEntity> blogMediaList = Arrays.asList(mockBlogMediaEntity, invalidBlogMedia);
    List<MediaEntity> mediaList = Collections.singletonList(mockMediaEntity); // 只包含有效媒体

    // Mock行为
    when(blogMapper.selectById(validBlogId)).thenReturn(mockBlogEntity);
    when(userMapper.selectById(validUserId)).thenReturn(mockUserEntity);
    when(blogMediaMapper.selectList(any())).thenReturn(blogMediaList);
    when(mediaMapper.selectBatchIds(any())).thenReturn(mediaList);
    when(commentMapper.selectCount(any())).thenReturn(0L);

    // 执行方法
    AdminBlogDetailResponseDTO result = adminService.getBlogDetail(validBlogId);

    // 验证媒体列表只包含有效媒体
    assertNotNull(result.getMediaList());
    assertEquals(1, result.getMediaList().size());
    assertEquals(validMediaId, result.getMediaList().get(0).getMediaId());
  }

  @Test
  void getBlogDetail_withDeletedBlog_shouldReturnCorrectDeletedStatus() {
    // 修改博客为已删除状态
    mockBlogEntity.setIsDeleted(DeleteFlag.DELETED.getCode());

    // Mock行为
    when(blogMapper.selectById(validBlogId)).thenReturn(mockBlogEntity);
    when(userMapper.selectById(validUserId)).thenReturn(mockUserEntity);
    when(blogMediaMapper.selectList(any())).thenReturn(Collections.emptyList());
    when(commentMapper.selectCount(any())).thenReturn(2L);

    // 执行方法
    AdminBlogDetailResponseDTO result = adminService.getBlogDetail(validBlogId);

    // 验证删除状态
    assertTrue(result.isDeleted());
  }
}
