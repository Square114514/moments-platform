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
@AutoConfigureMockMvc(addFilters = false)
class MyBlogsApiTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TokenManager tokenManager;

  private static final String TEST_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;

  private static boolean tokenInitialized = false;

  @BeforeEach
  void setUp() {
    if (!tokenInitialized) {
      tokenManager.storeUserToken(TEST_TOKEN, TEST_USER_ID);
      tokenInitialized = true;
    }
  }

  /** 未登录时应该返回 UNAUTHORIZED */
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

  /** 带上 token 时应该成功 */
  @Test
  void getMyBlogs_withToken_success() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", "Bearer " + TEST_TOKEN)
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
