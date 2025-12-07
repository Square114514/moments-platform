package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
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
@AutoConfigureMockMvc
class CommentCreateApiTest {

  @Autowired
  private MockMvc mockMvc;

  private static final String MOCK_TOKEN = "Bearer TEST_TOKEN";

  /** C1：正常发表评论 */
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
          .header("Authorization", MOCK_TOKEN)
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

  /** C3：内容为空 */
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
          .header("Authorization", MOCK_TOKEN)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }

  /** C4：blogId 非法 */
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
          .header("Authorization", MOCK_TOKEN)
          .contentType(MediaType.APPLICATION_JSON)
          .content(body)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.BAD_REQUEST.getCode()));
  }
}
