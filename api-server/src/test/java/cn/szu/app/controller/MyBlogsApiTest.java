package cn.szu.app.controller;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.MyBlogItemDTO;
import cn.szu.app.model.dto.MyBlogPageDTO;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MyBlogsApiTest {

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

  @BeforeEach
  void setUp() {
    UserAuthInterceptor userAuthInterceptor = new UserAuthInterceptor(tokenManager);
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService))
      .setControllerAdvice(new GlobalExceptionHandler())
      .addInterceptors(userAuthInterceptor)
      .build();

    when(tokenManager.getSession(TEST_TOKEN)).thenReturn(new SessionInfo(TEST_USER_ID, SessionType.USER));

    MyBlogPageDTO page = new MyBlogPageDTO();
    page.setPage(1);
    page.setSize(10);
    page.setBlogList(List.of(new MyBlogItemDTO()));
    when(blogService.getMyBlogs(eq(TEST_USER_ID), anyInt(), anyInt(), anyString())).thenReturn(page);
  }

  /** 未登录时应返回 UNAUTHORIZED */
  @Test
  void getMyBlogs_withoutToken_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .param("page", "1")
          .param("size", "10")
          .param("sort", "time")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }

  /** 带上 token 时应成功 */
  @Test
  void getMyBlogs_withToken_success() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", AUTH_HEADER)
          .param("page", "1")
          .param("size", "10")
          .param("sort", "time")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.page").value(1))
      .andExpect(jsonPath("$.data.size").value(10));
  }
}
