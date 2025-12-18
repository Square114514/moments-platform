package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.model.dto.blog.BlogPostRequestDTO;
import cn.szu.app.model.dto.blog.BlogPostRespDTO;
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
  private static final Long TEST_BLOG_ID = 2001L;
  private static final Long TEST_IMAGE_ID_1 = 3001L;
  private static final Long TEST_IMAGE_ID_2 = 3002L;




  private BlogEntity buildDeletedBlog(Long userId) {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(EXIST_BLOG_ID);
    blog.setUserId(userId);
    blog.setIsDeleted(1); // 已删除
    blog.setStatus(BlogStatus.PUBLISHED);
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
        blog.setStatus(BlogStatus.PUBLISHED); // 1=已发布（对应数据库默认值）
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
   * 测试场景：发布无图片的博客 - 正常流程
   */
  @Test
  void postBlog_WithoutImages_Success() {
    // 1. 构造请求参数
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试博客内容");
    dto.setImageIdList(null); // 无图片

    // 2. Mock 依赖行为
    // 模拟插入博客返回1（成功）
    when(blogMapper.insert(any(BlogEntity.class))).thenAnswer(invocation -> {
      // 模拟插入后设置博客ID（真实场景由MyBatis自增生成）
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(TEST_BLOG_ID);
      return 1;
    });

    // 3. 执行测试方法
    BlogPostRespDTO resp = blogService.postBlog(request, dto);

    // 4. 断言结果
    assertNotNull(resp);
    assertEquals(TEST_BLOG_ID, resp.getBlogId());
    assertEquals(BlogStatus.PUBLISHED, resp.getStatus()); // 状态为1（发布成功）
    assertNotNull(resp.getPublishTime()); // 发布时间非空

    // 5. 验证交互
    verify(blogMapper, times(1)).insert(any(BlogEntity.class)); // 博客插入执行1次
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class)); // 无图片，图片关联插入从未执行
  }

  /**
   * 测试场景：发布带9张以内图片的博客 - 正常流程
   */
  @Test
  void postBlog_WithValidImages_Success() {
    // 1. 构造请求参数（2张图片）
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试带图片的博客");
    dto.setImageIdList(new Long[]{TEST_IMAGE_ID_1, TEST_IMAGE_ID_2});

    // 2. Mock 依赖行为
    // 模拟博客插入成功并设置ID
    when(blogMapper.insert(any(BlogEntity.class))).thenAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(TEST_BLOG_ID);
      return 1;
    });

    // 模拟图片归属校验：图片上传者ID等于当前用户ID
    MediaEntity media1 = new MediaEntity();
    media1.setUploaderId(TEST_USER_ID);
    MediaEntity media2 = new MediaEntity();
    media2.setUploaderId(TEST_USER_ID);
    when(mediaMapper.selectById(TEST_IMAGE_ID_1)).thenReturn(media1);
    when(mediaMapper.selectById(TEST_IMAGE_ID_2)).thenReturn(media2);

    // 修复：替换 doNothing() → 模拟 insert 返回1（成功）
    when(blogMediaMapper.insert(any(BlogMediaEntity.class))).thenReturn(1);

    // 3. 执行测试方法
    BlogPostRespDTO resp = blogService.postBlog(request, dto);

    // 4. 断言结果
    assertNotNull(resp);
    assertEquals(TEST_BLOG_ID, resp.getBlogId());

    // 5. 验证交互
    verify(blogMapper, times(1)).insert(any(BlogEntity.class));
    verify(mediaMapper, times(1)).selectById(TEST_IMAGE_ID_1); // 校验图片1归属
    verify(mediaMapper, times(1)).selectById(TEST_IMAGE_ID_2); // 校验图片2归属
    verify(blogMediaMapper, times(2)).insert(any(BlogMediaEntity.class)); // 插入2条图片关联记录
  }

  /**
   * 测试场景：博客插入失败（返回非1）- 抛出业务异常
   */
  @Test
  void postBlog_BlogInsertFailed_ThrowException() {
    // 1. 构造请求参数
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试插入失败的博客");

    // 2. Mock 依赖行为：插入博客返回0（失败）
    when(blogMapper.insert(any(BlogEntity.class))).thenReturn(0);

    // 3. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.postBlog(request, dto));

    // 4. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态发布失败，请重试", exception.getMessage());

    // 5. 验证交互
    verify(blogMapper, times(1)).insert(any(BlogEntity.class));
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }


  /**
   * 测试场景：图片ID不合法（为空/负数）- 抛出业务异常
   */
  @Test
  void postBlog_InvalidImageId_ThrowException() {
    // 1. 构造请求参数（包含空ID和负数ID）
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试无效图片ID");
    dto.setImageIdList(new Long[]{null, -1L});

    // 2. Mock 博客插入成功
    when(blogMapper.insert(any(BlogEntity.class))).thenAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(TEST_BLOG_ID);
      return 1;
    });

    // 3. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.postBlog(request, dto));

    // 4. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertTrue(exception.getMessage().contains("图片ID不合法：null"));

    // 5. 验证交互
    verify(blogMapper, times(1)).insert(any(BlogEntity.class));
    verify(mediaMapper, never()).selectById(any()); // 图片ID不合法，未查询图片归属
  }

  /**
   * 测试场景：图片非本人上传 - 抛出业务异常
   */
  @Test
  void postBlog_ImageNotOwnedByUser_ThrowException() {
    // 1. 构造请求参数
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试非本人图片");
    dto.setImageIdList(new Long[]{TEST_IMAGE_ID_1});

    // 2. Mock 依赖行为
    when(blogMapper.insert(any(BlogEntity.class))).thenAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(TEST_BLOG_ID);
      return 1;
    });

    // 模拟图片上传者ID不等于当前用户ID
    MediaEntity media = new MediaEntity();
    media.setUploaderId(9999L); // 其他用户ID
    when(mediaMapper.selectById(TEST_IMAGE_ID_1)).thenReturn(media);

    // 3. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.postBlog(request, dto));

    // 4. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("存在非本人的图片ID，发布失败", exception.getMessage());

    // 5. 验证交互
    verify(mediaMapper, times(1)).selectById(TEST_IMAGE_ID_1);
    verify(blogMediaMapper, never()).insert(any(BlogMediaEntity.class));
  }

  /**
   * 测试场景：图片关联插入失败（抛异常）- 抛出业务异常
   */
  @Test
  void postBlog_BlogMediaInsertFailed_ThrowException() {
    // 1. 构造请求参数
    BlogPostRequestDTO dto = new BlogPostRequestDTO();
    dto.setContent("测试图片关联失败");
    dto.setImageIdList(new Long[]{TEST_IMAGE_ID_1});

    // 2. Mock 依赖行为
    when(blogMapper.insert(any(BlogEntity.class))).thenAnswer(invocation -> {
      BlogEntity blog = invocation.getArgument(0);
      blog.setBlogId(TEST_BLOG_ID);
      return 1;
    });

    // 图片归属校验通过
    MediaEntity media = new MediaEntity();
    media.setUploaderId(TEST_USER_ID);
    when(mediaMapper.selectById(TEST_IMAGE_ID_1)).thenReturn(media);

    // 模拟图片关联插入抛异常
    doThrow(new RuntimeException("数据库插入失败")).when(blogMediaMapper).insert(any(BlogMediaEntity.class));

    // 3. 执行测试并断言异常
    BusinessException exception = assertThrows(BusinessException.class, () -> blogService.postBlog(request, dto));

    // 4. 断言异常信息
    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("图片关联失败，发布失败", exception.getMessage());

    // 5. 验证交互
    verify(blogMediaMapper, times(1)).insert(any(BlogMediaEntity.class));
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
    blog.setStatus(BlogStatus.PUBLISHED); // 初始状态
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
