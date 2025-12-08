package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CommentCreateApiTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TokenManager tokenManager;

  // 原始 token 值（不带 Bearer 前缀）
  private static final String RAW_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;
  private static final String AUTH_HEADER = "Bearer " + RAW_TOKEN;

  // 防止每个测试方法重复塞同一个 token
  private static boolean tokenInitialized = false;

  @BeforeEach
  void setUp() {
    if (!tokenInitialized) {
      tokenManager.storeUserToken(RAW_TOKEN, TEST_USER_ID);
      tokenInitialized = true;
    }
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
