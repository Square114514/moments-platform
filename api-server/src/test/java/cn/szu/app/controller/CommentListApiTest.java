package cn.szu.app.controller;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.CommentPageDTO;
import cn.szu.app.service.BlogService;
import cn.szu.app.service.CommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentListApiTest {

  @Mock
  private CommentService commentService;

  @Mock
  private BlogService blogService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();

    CommentPageDTO page = new CommentPageDTO();
    page.setPage(1);
    page.setSize(10);
    page.setCommentList(List.of());
    when(commentService.getCommentsByBlogId(eq(1L), anyInt(), anyInt())).thenReturn(page);
  }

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
