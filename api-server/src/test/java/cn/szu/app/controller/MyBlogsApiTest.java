package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MyBlogsApiTest {

  @Autowired
  private MockMvc mockMvc;

  private static final String MOCK_TOKEN = "Bearer TEST_TOKEN";

  /** M1：正常获取第一页我的动态 */
  @Test
  void getMyBlogs_page1_success() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", MOCK_TOKEN)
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

  /** M2：未登录（缺少 Authorization）应该返回未授权 */
  @Test
  void getMyBlogs_withoutAuth_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .param("page", "1")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }

  /** M3：page=0 非法 */
  @Test
  void getMyBlogs_pageZero_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", MOCK_TOKEN)
          .param("page", "0")
          .param("size", "10")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }

  /** M4：size>100 非法 */
  @Test
  void getMyBlogs_sizeTooLarge_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", MOCK_TOKEN)
          .param("page", "1")
          .param("size", "101")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }

  /** M5：sort 非法值 */
  @Test
  void getMyBlogs_sortInvalid_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/my/blogs")
          .header("Authorization", MOCK_TOKEN)
          .param("page", "1")
          .param("size", "10")
          .param("sort", "xxx")
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }
}
