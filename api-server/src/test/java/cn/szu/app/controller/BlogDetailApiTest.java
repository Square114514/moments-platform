package cn.szu.app.controller;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.AuthorDTO;
import cn.szu.app.model.dto.BlogDetailDTO;
import cn.szu.app.service.BlogService;
import cn.szu.app.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BlogDetailApiTest {

  @Mock
  private BlogService blogService;

  @Mock
  private CommentService commentService;

  @Mock
  private TokenManager tokenManager;

  private MockMvc mockMvc;

  private static final String TEST_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;
  private static final String AUTH_HEADER = "Bearer " + TEST_TOKEN;
  private static final long EXISTING_BLOG_ID = 123L;

  @BeforeEach
  void setUp() {
    UserAuthInterceptor userAuthInterceptor = new UserAuthInterceptor(tokenManager);
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService))
      .setControllerAdvice(new GlobalExceptionHandler())
      .addInterceptors(userAuthInterceptor)
      .build();

    when(tokenManager.getSession(TEST_TOKEN)).thenReturn(new SessionInfo(TEST_USER_ID, SessionType.USER));

    BlogDetailDTO detail = new BlogDetailDTO();
    detail.setBlogId(EXISTING_BLOG_ID);
    detail.setContent("JUnit 测试用动态内容");
    detail.setImages(List.of());
    AuthorDTO author = new AuthorDTO();
    author.setUserId(TEST_USER_ID);
    author.setNickname("tester");
    detail.setAuthor(author);
    detail.setCommentCount(0);
    detail.setPublishTime("2024-01-01 00:00:00");
    when(blogService.getBlogDetail(EXISTING_BLOG_ID)).thenReturn(detail);
  }

  /** 正常获取详情（前提：已登录） */
  @Test
  void getBlogDetail_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", EXISTING_BLOG_ID)
          .header("Authorization", AUTH_HEADER)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.blogId").value((int) EXISTING_BLOG_ID));
  }

  /** blogId 非法（前提：已登录） */
  @Test
  void getBlogDetail_invalidBlogId_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 0L)
          .header("Authorization", AUTH_HEADER)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** 不带 token 时应返回未登录 */
  @Test
  void getBlogDetail_withoutToken_shouldReturnUnauthorized() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", EXISTING_BLOG_ID)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }
}
