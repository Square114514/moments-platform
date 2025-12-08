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
class BlogBoardApiTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TokenManager tokenManager;

  private static final String TEST_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;

  // 防止重复 put token 导致 Duplicated token 异常
  private static boolean tokenInitialized = false;

  @BeforeEach
  void setUp() {
    if (!tokenInitialized) {
      tokenManager.storeUserToken(TEST_TOKEN, TEST_USER_ID);
      tokenInitialized = true;
    }
  }

  /** B1: 正常获取第一页数据（需要登录） */
  @Test
  void getBlogs_page1_size10_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .header("Authorization", "Bearer " + TEST_TOKEN)
          .param("page", "1")
          .param("size", "10")
          .param("sort", "time")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.page").value(1))
      .andExpect(jsonPath("$.data.size").value(10))
      .andExpect(jsonPath("$.data.blogList").isArray());
  }

  /** B5: page=0 非法（在登录前提下，才测到参数校验） */
  @Test
  void getBlogs_pageZero_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .header("Authorization", "Bearer " + TEST_TOKEN)
          .param("page", "0")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** B8: size>100 非法 */
  @Test
  void getBlogs_sizeTooLarge_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .header("Authorization", "Bearer " + TEST_TOKEN)
          .param("page", "1")
          .param("size", "101")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** B11: sort 非法值 */
  @Test
  void getBlogs_sortInvalid_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .header("Authorization", "Bearer " + TEST_TOKEN)
          .param("page", "1")
          .param("size", "10")
          .param("sort", "xxx")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /*不带 token 就是 UNAUTHORIZED */
  @Test
  void getBlogs_withoutToken_shouldReturnUnauthorized() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .param("page", "1")
          .param("size", "10")
          .param("sort", "time")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }
}
