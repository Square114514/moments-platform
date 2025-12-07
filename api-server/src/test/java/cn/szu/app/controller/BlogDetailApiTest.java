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
@AutoConfigureMockMvc
class BlogDetailApiTest {

  @Autowired
  private MockMvc mockMvc;

  /** 正常获取详情 */
  @Test
  void getBlogDetail_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 1L)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      .andExpect(jsonPath("$.data.blogId").value(1))
      .andExpect(jsonPath("$.data.author").exists());
  }

  /** blogId 非法 */
  @Test
  void getBlogDetail_invalidBlogId_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 0L)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }
}
