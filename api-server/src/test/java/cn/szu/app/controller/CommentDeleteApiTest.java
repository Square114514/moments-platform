package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CommentDeleteApiTest {

  @Autowired
  private MockMvc mockMvc;

  private static final String MOCK_TOKEN = "Bearer TEST_TOKEN";

  /** 正常删除 */
  @Test
  void deleteComment_success() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 1L)
          .header("Authorization", MOCK_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()));
  }

  /** 未登录 */
  @Test
  void deleteComment_withoutAuth_shouldFail() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 1L)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }

  /** commentId 非法 */
  @Test
  void deleteComment_invalidId_shouldFail() throws Exception {
    mockMvc.perform(
        delete("/api/comments/{commentId}", 0L)
          .header("Authorization", MOCK_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }
}
