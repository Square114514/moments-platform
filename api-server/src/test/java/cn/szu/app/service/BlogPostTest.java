package cn.szu.app.service;

import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.BlogPostRequestDTO;
import cn.szu.app.model.dto.BlogPostRespDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.MediaEntity;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BlogServiceImpl#postBlog 方法测试类
 */
@ExtendWith(MockitoExtension.class) // 启用Mockito扩展
@MockitoSettings(strictness = Strictness.LENIENT)
class BlogServiceImplTest {

  // 模拟依赖的Mapper
  @Mock
  private BlogMapper blogMapper;

  @Mock
  private MediaMapper mediaMapper;

  @Mock
  private CommentMapper commentMapper;

  @Mock
  private BlogMediaMapper blogMediaMapper;

  @Mock
  private HttpServletRequest request; // 模拟HTTP请求

  // 待测试的服务类（自动注入Mock的依赖）
  @InjectMocks
  private BlogServiceImpl blogService;

  // 参数捕获器：用于验证插入的实体参数
  @Captor
  private ArgumentCaptor<BlogEntity> blogEntityCaptor;

  @Captor
  private ArgumentCaptor<MediaEntity> mediaEntityCaptor;

  @Captor
  private ArgumentCaptor<BlogMediaEntity> blogMediaEntityCaptor;

  @Captor
  private ArgumentCaptor<BlogEntity> blogUpdateCaptor; // 捕获更新后的BlogEntity

  @Captor
  private ArgumentCaptor<UpdateWrapper<CommentEntity>> commentWrapperCaptor; // 捕获评论更新的Wrappe

  // 测试固定数据
  private final Long TEST_USER_ID = 1001L;
  private final Long OTHER_USER_ID = 1002L; // 其他用户ID
  private final Long EXIST_BLOG_ID = 9999L; // 存在的动态ID
  private final Long NOT_EXIST_BLOG_ID = 8888L; // 不存在的动态ID
  private final String TEST_CONTENT = "测试动态内容";
  private final String[] TEST_IMAGE_URLS = {
    "https://test.com/image1.png",
    "https://test.com/image2.jpg"
  };



  private BlogEntity buildDeletedBlog(Long userId) {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(EXIST_BLOG_ID);
    blog.setUserId(userId);
    blog.setIsDeleted(1); // 已删除
    blog.setStatus(1);
    return blog;
  }

  @BeforeEach
  void setUp() {
    // 1. 设置请求中的当前用户ID
    when(request.getAttribute("currUserId")).thenReturn(TEST_USER_ID);

    // 2. 模拟blogMapper.insert：模拟数据库默认值（关键修复）
    doAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(9999L); // 模拟自增ID

      // 核心：模拟数据库publishTime默认值（当前时间）
      if (blog.getPublishTime() == null) {
        blog.setPublishTime(LocalDateTime.now());
      }

      // 可选：若status也有默认值，同步模拟
      if (blog.getStatus() == null) {
        blog.setStatus(1); // 1=已发布（对应数据库默认值）
      }

      return 1; // 返回受影响行数
    }).when(blogMapper).insert(any(BlogEntity.class));

    // 3. 模拟mediaMapper.insert（lenient放宽校验 + 修复循环调用）
    lenient().doAnswer(invocation -> {
      MediaEntity media = invocation.getArgument(0);
      media.setMediaId(8888L + Math.abs(invocation.hashCode() % 1000));
      return 1;
    }).when(mediaMapper).insert(any(MediaEntity.class));

    // 4. 模拟blogMediaMapper.insert（lenient放宽校验）
    lenient().when(blogMediaMapper.insert(any(BlogMediaEntity.class))).thenReturn(1);
  }

  /**
   * 测试场景1：发布无图片的动态
   */
  @Test
  void postBlog_WithoutImages_Success() {
    // 1. 构造请求DTO
    BlogPostRequestDTO requestDTO = new BlogPostRequestDTO();
    requestDTO.setContent(TEST_CONTENT);
    requestDTO.setImages(null); // 无图片

    // 2. 执行测试方法
    BlogPostRespDTO response = blogService.postBlog(request, requestDTO);

    // 3. 验证结果
    // 3.1 响应参数验证
    assertNotNull(response);
    assertEquals(9999L, response.getBlogId()); // 模拟的博客ID
    assertNotNull(response.getPublishTime());
    assertNotNull(response.getStatus()); // 原代码未设置status，此处根据实际业务调整

    // 3.2 BlogMapper调用验证
    verify(blogMapper, times(1)).insert(blogEntityCaptor.capture());
    BlogEntity savedBlog = blogEntityCaptor.getValue();
    assertEquals(TEST_USER_ID, savedBlog.getUserId());
    assertEquals(TEST_CONTENT, savedBlog.getContent());

    // 3.3 媒体相关Mapper未被调用
    verify(mediaMapper, never()).insert(any(MediaEntity.class));
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  /**
   * 测试场景2：发布带图片的动态（正常图片URL）
   * 注：此处mock了parseImageMeta方法，避免真实HTTP请求
   */
  @Test
  void postBlog_WithImages_Success() throws Exception {
    // 1. 构造请求DTO
    BlogPostRequestDTO requestDTO = new BlogPostRequestDTO();
    requestDTO.setContent(TEST_CONTENT);
    requestDTO.setImages(TEST_IMAGE_URLS);

    // 2. Mock内部的parseImageMeta方法（避免真实HTTP请求）
    BlogServiceImpl spyService = spy(blogService);
    doReturn(new BlogServiceImpl.ImageMetaInfo(1024L, 800, 600, "png"))
      .when(spyService).parseImageMeta(anyString());

    // 3. 执行测试方法
    BlogPostRespDTO response = spyService.postBlog(request, requestDTO);

    // 4. 验证结果
    // 4.1 响应参数验证
    assertNotNull(response);
    assertEquals(9999L, response.getBlogId());

    // 4.2 BlogMapper调用验证
    verify(blogMapper, times(1)).insert(any(BlogEntity.class));

    // 4.3 MediaMapper调用验证（2张图片，调用2次）
    verify(mediaMapper, times(2)).insert(mediaEntityCaptor.capture());
    verify(blogMediaMapper, times(2)).insert(blogMediaEntityCaptor.capture());

    // 4.4 媒体实体参数验证
    List<MediaEntity> savedMedias = mediaEntityCaptor.getAllValues();
    for (int i = 0; i < savedMedias.size(); i++) {
      MediaEntity media = savedMedias.get(i);
      assertEquals(TEST_USER_ID, media.getUploaderId());
      assertEquals(1, media.getMediaType()); // 1=图片
      assertEquals(TEST_IMAGE_URLS[i], media.getMediaPath());
      assertEquals(1024, media.getFileSize()); // mock的文件大小
      assertEquals(800, media.getWidth());
      assertEquals(600, media.getHeight());
      assertEquals("png", media.getFileFormat());
    }

    // 4.5 博客-媒体关联实体验证
    List<BlogMediaEntity> savedBlogMedias = blogMediaEntityCaptor.getAllValues();
    for (int i = 0; i < savedBlogMedias.size(); i++) {
      BlogMediaEntity blogMedia = savedBlogMedias.get(i);
      assertEquals(9999L, blogMedia.getBlogId());
      assertNotNull(blogMedia.getMediaId());
      assertEquals(i + 1, blogMedia.getSortOrder()); // 排序序号从1开始
    }
  }

  /**
   * 测试场景3：发布带空图片URL的动态（跳过空URL）
   */
  @Test
  void postBlog_WithEmptyImageUrl_SkipEmpty() throws Exception {
    // 1. 构造包含空URL的图片数组
    String[] imageUrls = {
      "", // 空字符串
      null, // null
      "https://test.com/valid.png"
    };
    BlogPostRequestDTO requestDTO = new BlogPostRequestDTO();
    requestDTO.setContent(TEST_CONTENT);
    requestDTO.setImages(imageUrls);

    // 2. Mock parseImageMeta方法
    BlogServiceImpl spyService = spy(blogService);
    doReturn(new BlogServiceImpl.ImageMetaInfo(2048L, 1080, 720, "png"))
      .when(spyService).parseImageMeta(anyString());

    // 3. 执行测试方法
    BlogPostRespDTO response = spyService.postBlog(request, requestDTO);

    // 4. 验证：仅有效URL被处理（调用1次媒体插入）
    assertNotNull(response);
    verify(mediaMapper, times(1)).insert(any(MediaEntity.class));
    verify(blogMediaMapper, times(1)).insert(any(BlogMediaEntity.class));
  }

  /**
   * 测试场景4：图片URL解析失败（抛出异常）
   */
  @Test
  void postBlog_ImageParseFailed_ThrowException() throws Exception {
    // 1. 构造请求DTO
    BlogPostRequestDTO requestDTO = new BlogPostRequestDTO();
    requestDTO.setContent(TEST_CONTENT);
    requestDTO.setImages(new String[]{"https://test.com/invalid.jpg"});

    // 2. Mock parseImageMeta抛出异常
    BlogServiceImpl spyService = spy(blogService);
    doThrow(new RuntimeException("图片解析失败"))
      .when(spyService).parseImageMeta(anyString());

    // 3. 执行测试并验证异常
    RuntimeException exception = assertThrows(RuntimeException.class, () -> spyService.postBlog(request, requestDTO));
    assertEquals("解析图片[https://test.com/invalid.jpg]失败：图片解析失败", exception.getMessage());

    // 4. 验证：博客已插入，但媒体未插入
    verify(blogMapper, times(1)).insert(any(BlogEntity.class));
    verify(mediaMapper, never()).insert(any(MediaEntity.class));
  }

//  @Test
//  void deleteBlog_ValidUser_ExistBlog_Success() {
//    // 1. 准备Mock数据（修复isDeleted字段类型：用Boolean而非1）
//    BlogEntity normalBlog = buildNormalBlog(TEST_USER_ID);
//    normalBlog.setIsDeleted(0); // 确保是Boolean类型（false=未删除）
//    when(blogMapper.selectById(EXIST_BLOG_ID)).thenReturn(normalBlog);
//
//    // 2. Mock blogMapper.update（LambdaUpdateWrapper版本）
//    // 捕获Wrapper并验证条件，避免触发真实Lambda缓存逻辑
//    doAnswer(invocation -> {
//      // 获取update的两个参数：null + LambdaUpdateWrapper
//      BlogEntity nullEntity = invocation.getArgument(0);
//      LambdaUpdateWrapper<BlogEntity> actualWrapper = invocation.getArgument(1);
//
//      // 验证Wrapper的核心条件和更新字段
//      // 方式：通过SQL片段验证（避开Lambda缓存）
//      String sqlSegment = actualWrapper.getSqlSegment();
//      assertTrue(sqlSegment.contains("blog_id = " + EXIST_BLOG_ID)); // 验证WHERE条件
//      assertTrue(sqlSegment.contains("is_deleted = 1")); // 验证设置删除标记
//      assertTrue(sqlSegment.contains("status = 4")); // 验证设置状态
//
//      return 1; // 模拟更新成功
//    }).when(blogMapper).update(isNull(), any(LambdaUpdateWrapper.class));
//
//    // 3. Mock commentMapper.update（LambdaUpdateWrapper版本）
//    doAnswer(invocation -> {
//      LambdaUpdateWrapper<CommentEntity> actualWrapper = invocation.getArgument(1);
//      String sqlSegment = actualWrapper.getSqlSegment();
//      assertTrue(sqlSegment.contains("blog_id = " + EXIST_BLOG_ID));
//      assertTrue(sqlSegment.contains("is_deleted = 1"));
//      assertTrue(sqlSegment.contains("status = 0"));
//      return 1;
//    }).when(commentMapper).update(isNull(), any(LambdaUpdateWrapper.class));
//
//    // 4. 执行删除方法
//    BlogDeleteRespDTO response = blogService.deleteBlog(TEST_USER_ID, EXIST_BLOG_ID);
//
//    // 5. 验证响应（修复isDeleted断言：业务代码中blog对象的status未更新，需注意）
//    assertNotNull(response);
//    assertEquals(EXIST_BLOG_ID, response.getBlogId());
//    assertEquals(1, response.getStatus()); // 原blog对象的status仍为1（因为用Wrapper更新，未修改原对象）
//
//    // 6. 验证Blog更新（改为验证update(null, wrapper)被调用1次）
//    verify(blogMapper, times(1)).update(isNull(), any(LambdaUpdateWrapper.class));
//
//    // 7. 验证评论更新
//    verify(commentMapper, times(1)).update(isNull(), any(LambdaUpdateWrapper.class));
//
//    // 8. 验证媒体表无操作
//    verify(mediaMapper, never()).update(any(), any());
//  }
//
  // 修复buildNormalBlog方法：isDeleted用Boolean类型
  private BlogEntity buildNormalBlog(Long userId) {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(EXIST_BLOG_ID);
    blog.setUserId(userId);
    blog.setIsDeleted(0); // Boolean类型：false=未删除
    blog.setStatus(1); // 初始状态
    return blog;
  }

  // ===== 测试场景2：删除他人动态（权限不足）=====
  @Test
  void deleteBlog_OtherUserBlog_NoPermission() {
    // 1. 准备Mock数据：动态属于其他用户
    BlogEntity otherUserBlog = buildNormalBlog(OTHER_USER_ID);
    when(blogMapper.selectById(EXIST_BLOG_ID)).thenReturn(otherUserBlog);

    // 2. 执行测试方法并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.deleteBlog(TEST_USER_ID, EXIST_BLOG_ID));

    // 3. 验证异常信息
    assertEquals(1001, exception.getCode()); // 替换为你实际的错误码字段
    assertEquals("用户没有删除该动态的权限", exception.getMessage());

    // 4. 验证无更新操作
    verify(blogMapper, never()).updateById(any(BlogEntity.class));
    verify(commentMapper, never()).update(any(), any());
  }

  // ===== 测试场景3：删除不存在的动态 =====
  @Test
  void deleteBlog_BlogNotExist_ThrowException() {
    // 1. 准备Mock数据：查询返回null（动态不存在）
    when(blogMapper.selectById(NOT_EXIST_BLOG_ID)).thenReturn(null);

    // 2. 执行测试方法并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.deleteBlog(TEST_USER_ID, NOT_EXIST_BLOG_ID));

    // 3. 验证异常信息
    assertEquals(1001, exception.getCode());
    assertEquals("动态不存在或已删除", exception.getMessage());

    // 4. 验证无更新操作
    verify(blogMapper, never()).updateById(any(BlogEntity.class));
    verify(commentMapper, never()).update(any(), any());
  }

  // ===== 测试场景4：删除已被逻辑删除的动态 =====
  @Test
  void deleteBlog_BlogAlreadyDeleted_ThrowException() {
    // 1. 准备Mock数据：动态已被删除
    BlogEntity deletedBlog = buildDeletedBlog(TEST_USER_ID);
    when(blogMapper.selectById(EXIST_BLOG_ID)).thenReturn(deletedBlog);

    // 2. 执行测试方法并验证异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.deleteBlog(TEST_USER_ID, EXIST_BLOG_ID));

    // 3. 验证异常信息
    assertEquals(1001, exception.getCode());
    assertEquals("动态不存在或已删除", exception.getMessage());

    // 4. 验证无更新操作
    verify(blogMapper, never()).updateById(any(BlogEntity.class));
    verify(commentMapper, never()).update(any(), any());
  }


}
