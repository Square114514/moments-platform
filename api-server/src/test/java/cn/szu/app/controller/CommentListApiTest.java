package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CommentListApiTest {

  @Autowired
  private MockMvc mockMvc;

  /** 正常获取评论列表 */
  @Test
  void getComments_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}/comments", 1L)
          .param("page", "1")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.page").value(1))
      .andExpect(jsonPath("$.data.size").value(10))
      .andExpect(jsonPath("$.data.commentList").isArray());
  }

  /** blogId 非法 */
  @Test
  void getComments_invalidBlogId_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}/comments", 0L)
          .param("page", "1")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** page=0 非法 */
  @Test
  void getComments_pageZero_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}/comments", 1L)
          .param("page", "0")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }
}
