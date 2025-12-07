package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BlogBoardApiTest {

  @Autowired
  private MockMvc mockMvc;

  /** B1: 正常获取第一页数据 */
  @Test
  void getBlogs_page1_size10_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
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

  /** B5: page=0 非法 */
  @Test
  void getBlogs_pageZero_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .param("page", "0")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }

  /** B8: size>100 非法 */
  @Test
  void getBlogs_sizeTooLarge_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .param("page", "1")
          .param("size", "101")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }

  /** B11: sort 非法值 */
  @Test
  void getBlogs_sortInvalid_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs")
          .param("page", "1")
          .param("size", "10")
          .param("sort", "xxx")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }
}
