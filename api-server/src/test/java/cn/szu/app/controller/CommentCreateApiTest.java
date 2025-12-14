package cn.szu.app.controller;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.CommentDTO;
import cn.szu.app.model.dto.CommentUserDTO;
import cn.szu.app.service.BlogService;
import cn.szu.app.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentCreateApiTest {

  @Mock
  private CommentService commentService;

  @Mock
  private BlogService blogService;

  @Mock
  private TokenManager tokenManager;

  private MockMvc mockMvc;

  private static final String RAW_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;
  private static final String AUTH_HEADER = "Bearer " + RAW_TOKEN;

  @BeforeEach
  void setUp() {
    UserAuthInterceptor userAuthInterceptor = new UserAuthInterceptor(tokenManager);
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService))
      .setControllerAdvice(new GlobalExceptionHandler())
      .addInterceptors(userAuthInterceptor)
      .build();

    when(tokenManager.getSession(RAW_TOKEN)).thenReturn(new SessionInfo(TEST_USER_ID, SessionType.USER));

    CommentDTO dto = new CommentDTO();
    dto.setCommentId(101L);
    dto.setBlogId(1L);
    dto.setContent("今天天气不错");
    dto.setParentId(0L);
    dto.setCommentTime("2024-01-01 00:00:00");
    CommentUserDTO user = new CommentUserDTO();
    user.setUserId(TEST_USER_ID);
    user.setNickname("tester");
    dto.setUser(user);
    when(commentService.addComment(eq(1L), eq(TEST_USER_ID), eq("今天天气不错"), anyLong())).thenReturn(dto);
  }

  /** C1：正常发表评论（已登录） */
  @Test
  void addComment_success() throws Exception {
    String body = """
        {
          "content": "今天天气不错",
          "parentId": 0
        }
        """;

    mockMvc.perform(
        post("/api/blogs/{blogId}/comments", 1L)
          .header("Authorization", AUTH_HEADER)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.commentId").value(notNullValue()))
      .andExpect(jsonPath("$.data.blogId").value(1))
      .andExpect(jsonPath("$.data.content").value("今天天气不错"))
      .andExpect(jsonPath("$.data.user").isMap());
  }

  /** C2：未登录发表评论 */
  @Test
  void addComment_withoutAuth_shouldFail() throws Exception {
    String body = """
        {
          "content": "测试未登录",
          "parentId": 0
        }
        """;

    mockMvc.perform(
        post("/api/blogs/{blogId}/comments", 1L)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }

  /** C3：内容为空（已登录，测参数校验） */
  @Test
  void addComment_emptyContent_shouldFail() throws Exception {
    String body = """
        {
          "content": "   ",
          "parentId": 0
        }
        """;

    mockMvc.perform(
        post("/api/blogs/{blogId}/comments", 1L)
          .header("Authorization", AUTH_HEADER)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** C4：blogId 非法（已登录，测参数校验） */
  @Test
  void addComment_invalidBlogId_shouldFail() throws Exception {
    String body = """
        {
          "content": "测试非法 blogId",
          "parentId": 0
        }
        """;

    mockMvc.perform(
        post("/api/blogs/{blogId}/comments", 0L)
          .header("Authorization", AUTH_HEADER)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }
}
