package cn.szu.app.controller;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import cn.szu.app.handler.GlobalExceptionHandler;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentDeleteApiTest {

  @Mock
  private CommentService commentService;

  @Mock
  private BlogService blogService;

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
    when(commentService.deleteComment(eq(1L), eq(TEST_USER_ID))).thenReturn(true);
  }

  /** 正常删除自己的评论（已登录） */
  @Test
  void deleteComment_success() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 1L)
          .header("Authorization", AUTH_HEADER)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()));
  }

  /** commentId 非法（已登录，否则会先变成UNAUTHORIZED） */
  @Test
  void deleteComment_invalidId_shouldFail() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 0L)
          .header("Authorization", AUTH_HEADER)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** 不带 token，应返回未登录 */
  @Test
  void deleteComment_withoutToken_shouldReturnUnauthorized() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 1L)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }
}
