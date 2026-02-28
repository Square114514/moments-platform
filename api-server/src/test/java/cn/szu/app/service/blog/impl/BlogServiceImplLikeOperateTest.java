package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogLikeOperateResponseDTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("BlogServiceImpl#likeOperate 测试")
class BlogServiceImplLikeOperateTest {

  @Mock
  private BlogMapper blogMapper;

  @Mock
  private CommentMapper commentMapper;

  @Mock
  private UserMapper userMapper;

  @Mock
  private MediaMapper mediaMapper;

  @Mock
  private BlogMediaMapper blogMediaMapper;

  @Mock
  private UploadProperties uploadProperties;

  @Mock
  private LikeRecordMapper likeRecordMapper;

  @Mock
  private BlogStatsMapper blogStatsMapper;

  @Mock
  private UserStatsMapper userStatsMapper;

  @InjectMocks
  private BlogServiceImpl blogService;

  private static final Long TEST_USER_ID = 1001L;
  private static final Long TEST_AUTHOR_ID = 1002L;
  private static final Long TEST_BLOG_ID = 2001L;
  private static final Long NON_EXISTENT_BLOG_ID = 9999L;
  private static final Long NON_EXISTENT_USER_ID = 9999L;

  @BeforeEach
  void setUp() {
  }

  @Test
  @DisplayName("1. 点赞成功 - 首次点赞，博客和用户都存在")
  void likeOperate_FirstLike_Success() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_AUTHOR_ID);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    UserEntity user = new UserEntity();
    user.setUserId(TEST_USER_ID);

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(userMapper.selectById(TEST_USER_ID)).thenReturn(user);
    when(likeRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
    when(blogStatsMapper.selectById(TEST_BLOG_ID)).thenReturn(null);
    when(userStatsMapper.selectById(TEST_AUTHOR_ID)).thenReturn(null);
    when(likeRecordMapper.insert(any(LikeRecordEntity.class))).thenReturn(1);
    when(blogStatsMapper.insert(any(BlogStatsEntity.class))).thenReturn(1);
    when(userStatsMapper.insert(any(UserStatsEntity.class))).thenReturn(1);
    when(blogStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);
    when(userStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

    BlogLikeOperateResponseDTO response = blogService.likeOperate(TEST_USER_ID, TEST_BLOG_ID);

    assertNotNull(response);
    assertEquals(1, response.getCurrentLikeCount());
    verify(likeRecordMapper).insert(any(LikeRecordEntity.class));
    verify(blogStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    verify(userStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
  }

  @Test
  @DisplayName("2. 点赞成功 - 再次点击取消点赞")
  void likeOperate_Unlike_Success() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_AUTHOR_ID);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    UserEntity user = new UserEntity();
    user.setUserId(TEST_USER_ID);

    LikeRecordEntity existingLike = new LikeRecordEntity();
    existingLike.setBlogId(TEST_BLOG_ID);
    existingLike.setUserId(TEST_USER_ID);
    existingLike.setCreateTime(LocalDateTime.now());

    BlogStatsEntity blogStats = new BlogStatsEntity();
    blogStats.setBlogId(TEST_BLOG_ID);
    blogStats.setLikeCount(1);

    UserStatsEntity authorStats = new UserStatsEntity();
    authorStats.setUserId(TEST_AUTHOR_ID);
    authorStats.setLikeReceivedCount(1);

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(userMapper.selectById(TEST_USER_ID)).thenReturn(user);
    when(likeRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
    when(blogStatsMapper.selectById(TEST_BLOG_ID)).thenReturn(blogStats);
    when(userStatsMapper.selectById(TEST_AUTHOR_ID)).thenReturn(authorStats);
    when(likeRecordMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
    when(blogStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);
    when(userStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

    BlogLikeOperateResponseDTO response = blogService.likeOperate(TEST_USER_ID, TEST_BLOG_ID);

    assertNotNull(response);
    assertEquals(0, response.getCurrentLikeCount());
    verify(likeRecordMapper).delete(any(LambdaQueryWrapper.class));
    verify(blogStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    verify(userStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
  }

  @Test
  @DisplayName("3. 点赞失败 - 动态不存在")
  void likeOperate_BlogNotExist_ThrowException() {
    when(blogMapper.selectById(NON_EXISTENT_BLOG_ID)).thenReturn(null);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> blogService.likeOperate(TEST_USER_ID, NON_EXISTENT_BLOG_ID));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());
  }

  @Test
  @DisplayName("4. 点赞失败 - 动态已删除")
  void likeOperate_BlogDeleted_ThrowException() {
    BlogEntity deletedBlog = new BlogEntity();
    deletedBlog.setBlogId(TEST_BLOG_ID);
    deletedBlog.setIsDeleted(DeleteFlag.DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(deletedBlog);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> blogService.likeOperate(TEST_USER_ID, TEST_BLOG_ID));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());
  }

  @Test
  @DisplayName("5. 点赞失败 - 用户不存在")
  void likeOperate_UserNotExist_ThrowException() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_AUTHOR_ID);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(userMapper.selectById(NON_EXISTENT_USER_ID)).thenReturn(null);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> blogService.likeOperate(NON_EXISTENT_USER_ID, TEST_BLOG_ID));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("用户不存在", exception.getMessage());
  }

  @Test
  @DisplayName("6. 自己点赞自己 - 不增加作者获赞数")
  void likeOperate_SelfLike_NotIncreaseAuthorStats() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_ID);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    UserEntity user = new UserEntity();
    user.setUserId(TEST_USER_ID);

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(userMapper.selectById(TEST_USER_ID)).thenReturn(user);
    when(likeRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
    when(blogStatsMapper.selectById(TEST_BLOG_ID)).thenReturn(null);
    when(userStatsMapper.selectById(TEST_USER_ID)).thenReturn(null);
    when(likeRecordMapper.insert(any(LikeRecordEntity.class))).thenReturn(1);
    when(blogStatsMapper.insert(any(BlogStatsEntity.class))).thenReturn(1);
    when(userStatsMapper.insert(any(UserStatsEntity.class))).thenReturn(1);
    when(blogStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

    BlogLikeOperateResponseDTO response = blogService.likeOperate(TEST_USER_ID, TEST_BLOG_ID);

    assertNotNull(response);
    assertEquals(1, response.getCurrentLikeCount());
    verify(likeRecordMapper).insert(any(LikeRecordEntity.class));
    verify(blogStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    verify(userStatsMapper, never()).update(isNull(), any(LambdaUpdateWrapper.class));
  }

  @Test
  @DisplayName("7. 取消自己给自己的点赞 - 不减少作者获赞数")
  void likeOperate_SelfUnlike_NotDecreaseAuthorStats() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_ID);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    UserEntity user = new UserEntity();
    user.setUserId(TEST_USER_ID);

    LikeRecordEntity existingLike = new LikeRecordEntity();
    existingLike.setBlogId(TEST_BLOG_ID);
    existingLike.setUserId(TEST_USER_ID);

    BlogStatsEntity blogStats = new BlogStatsEntity();
    blogStats.setBlogId(TEST_BLOG_ID);
    blogStats.setLikeCount(1);

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(userMapper.selectById(TEST_USER_ID)).thenReturn(user);
    when(likeRecordMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingLike);
    when(blogStatsMapper.selectById(TEST_BLOG_ID)).thenReturn(blogStats);
    when(likeRecordMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
    when(blogStatsMapper.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

    BlogLikeOperateResponseDTO response = blogService.likeOperate(TEST_USER_ID, TEST_BLOG_ID);

    assertNotNull(response);
    assertEquals(0, response.getCurrentLikeCount());
    verify(likeRecordMapper).delete(any(LambdaQueryWrapper.class));
    verify(blogStatsMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    verify(userStatsMapper, never()).update(isNull(), any(LambdaUpdateWrapper.class));
  }
}
