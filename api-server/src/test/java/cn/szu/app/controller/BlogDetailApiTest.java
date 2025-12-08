package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // 关掉 Spring Security 的 filter，只保留你自己的拦截器
class BlogDetailApiTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TokenManager tokenManager;

  private static final String TEST_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;

  // 防止每个测试方法重复塞同一个 token
  private static boolean tokenInitialized = false;

  @BeforeEach
  void setUp() {
    if (!tokenInitialized) {
      tokenManager.storeUserToken(TEST_TOKEN, TEST_USER_ID);
      tokenInitialized = true;
    }
  }

  /** 正常获取详情（前提：已登录） */
  @Test
  void getBlogDetail_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 1L)
          .header("Authorization", "Bearer " + TEST_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.blogId").value(1));
  }

  /** blogId 非法（前提：已登录，否则先被拦截成 UNAUTHORIZED） */
  @Test
  void getBlogDetail_invalidBlogId_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 0L)
          .header("Authorization", "Bearer " + TEST_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /**不带 token 时应该返回未登录 */
  @Test
  void getBlogDetail_withoutToken_shouldReturnUnauthorized() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 1L)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }
}
