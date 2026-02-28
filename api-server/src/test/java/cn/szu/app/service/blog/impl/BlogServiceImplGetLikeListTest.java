package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.blog.BlogLikeListResponseDTO;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("BlogServiceImpl#getLikeList 测试")
class BlogServiceImplGetLikeListTest {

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

  private static final Long TEST_BLOG_ID = 2001L;
  private static final Long TEST_USER_1 = 1001L;
  private static final Long TEST_USER_2 = 1002L;
  private static final Long TEST_USER_3 = 1003L;
  private static final Long NON_EXISTENT_BLOG_ID = 9999L;

  @BeforeEach
  void setUp() {
  }

  @Test
  @DisplayName("1. 获取点赞用户列表成功 - 有多个点赞用户")
  void getLikeList_HasLikes_Success() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_1);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    LikeRecordEntity like1 = new LikeRecordEntity();
    like1.setBlogId(TEST_BLOG_ID);
    like1.setUserId(TEST_USER_1);
    like1.setCreateTime(LocalDateTime.now().minusDays(1));

    LikeRecordEntity like2 = new LikeRecordEntity();
    like2.setBlogId(TEST_BLOG_ID);
    like2.setUserId(TEST_USER_2);
    like2.setCreateTime(LocalDateTime.now());

    LikeRecordEntity like3 = new LikeRecordEntity();
    like3.setBlogId(TEST_BLOG_ID);
    like3.setUserId(TEST_USER_3);
    like3.setCreateTime(LocalDateTime.now().minusHours(1));

    UserEntity user1 = new UserEntity();
    user1.setUserId(TEST_USER_1);
    user1.setNickname("用户1");
    user1.setAvatar("avatar1.jpg");

    UserEntity user2 = new UserEntity();
    user2.setUserId(TEST_USER_2);
    user2.setNickname("用户2");
    user2.setAvatar("avatar2.jpg");

    UserEntity user3 = new UserEntity();
    user3.setUserId(TEST_USER_3);
    user3.setNickname("用户3");
    user3.setAvatar("avatar3.jpg");

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(likeRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);
    when(likeRecordMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
      .thenAnswer(invocation -> {
        Page<LikeRecordEntity> result = new Page<>(1, 10);
        result.setRecords(List.of(like2, like3, like1));
        result.setTotal(3L);
        return result;
      });
    when(userMapper.selectBatchIds(Set.of(TEST_USER_1, TEST_USER_2, TEST_USER_3)))
      .thenReturn(List.of(user1, user2, user3));

    BlogLikeListResponseDTO response = blogService.getLikeList(TEST_BLOG_ID, 1, 10);

    assertNotNull(response);
    assertEquals(3L, response.getTotal());
    assertEquals(3, response.getUserList().size());

    BlogLikeListResponseDTO.UserInfoDTO firstUser = response.getUserList().get(0);
    assertEquals(TEST_USER_2, firstUser.getUserId());
    assertEquals("用户2", firstUser.getNickname());
    assertEquals("avatar2.jpg", firstUser.getAvatar());
  }

  @Test
  @DisplayName("2. 获取点赞用户列表成功 - 没有点赞用户")
  void getLikeList_NoLikes_Success() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_1);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(likeRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

    BlogLikeListResponseDTO response = blogService.getLikeList(TEST_BLOG_ID, 1, 10);

    assertNotNull(response);
    assertEquals(0L, response.getTotal());
    assertTrue(response.getUserList().isEmpty());
  }

  @Test
  @DisplayName("3. 获取点赞用户列表失败 - 动态不存在")
  void getLikeList_BlogNotExist_ThrowException() {
    when(blogMapper.selectById(NON_EXISTENT_BLOG_ID)).thenReturn(null);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> blogService.getLikeList(NON_EXISTENT_BLOG_ID, 1, 10));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());
  }

  @Test
  @DisplayName("4. 获取点赞用户列表失败 - 动态已删除")
  void getLikeList_BlogDeleted_ThrowException() {
    BlogEntity deletedBlog = new BlogEntity();
    deletedBlog.setBlogId(TEST_BLOG_ID);
    deletedBlog.setIsDeleted(DeleteFlag.DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(deletedBlog);

    BusinessException exception = assertThrows(BusinessException.class,
      () -> blogService.getLikeList(TEST_BLOG_ID, 1, 10));

    assertEquals(ErrorCode.PARAM_INVALID.getCode(), exception.getCode());
    assertEquals("动态不存在或已被删除", exception.getMessage());
  }

  @Test
  @DisplayName("5. 分页参数校验 - page 小于 1")
  void getLikeList_PageLessThanOne_ShouldAdjust() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_1);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(likeRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

    BlogLikeListResponseDTO response = blogService.getLikeList(TEST_BLOG_ID, 0, 10);

    assertNotNull(response);
    assertEquals(0L, response.getTotal());
  }

  @Test
  @DisplayName("6. 分页参数校验 - size 超出范围")
  void getLikeList_SizeOutOfRange_ShouldAdjust() {
    BlogEntity blog = new BlogEntity();
    blog.setBlogId(TEST_BLOG_ID);
    blog.setUserId(TEST_USER_1);
    blog.setIsDeleted(DeleteFlag.NOT_DELETED.getCode());

    when(blogMapper.selectById(TEST_BLOG_ID)).thenReturn(blog);
    when(likeRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

    BlogLikeListResponseDTO response = blogService.getLikeList(TEST_BLOG_ID, 1, 200);

    assertNotNull(response);
    assertEquals(0L, response.getTotal());
  }
}
