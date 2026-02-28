package cn.szu.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.blog.BlogLikeOperateRequestDTO;
import cn.szu.app.model.dto.blog.BlogLikeOperateResponseDTO;
import cn.szu.app.service.blog.BlogService;
import cn.szu.app.service.comment.CommentService;
import cn.szu.app.common.auth.TokenManager;

@ExtendWith(MockitoExtension.class)
@DisplayName("点赞控制器测试")
class BlogLikeOperateControllerTest {

  private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Mock
  private BlogService blogService;

  @Mock
  private CommentService commentService;

  @Mock
  private TokenManager tokenManager;

  private BlogLikeOperateRequestDTO likeRequest;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService, tokenManager))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();

    likeRequest = new BlogLikeOperateRequestDTO();
    likeRequest.setBlogId(1L);
  }

  @Test
  @DisplayName("1. 点赞 - 成功路径")
  void testLikeSuccess() throws Exception {
    BlogLikeOperateResponseDTO response = new BlogLikeOperateResponseDTO();
    response.setCurrentLikeCount(1);

    when(blogService.likeOperate(any(Long.class), any(Long.class))).thenReturn(response);

    MvcResult result = mockMvc.perform(post("/api/blog/like-operate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(likeRequest))
        .requestAttr("currUserId", 1L))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isZero();
    assertThat(apiResp.getData()).isNotNull();
  }

  @Test
  @DisplayName("2. 点赞 - 用户未登录")
  void testLikeWithoutLogin() throws Exception {
    MvcResult result = mockMvc.perform(post("/api/blog/like-operate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(likeRequest)))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("用户未登录");
  }

  @Test
  @DisplayName("3. 点赞 - blogId 不合法")
  void testLikeWithInvalidBlogId() throws Exception {
    BlogLikeOperateRequestDTO invalidRequest = new BlogLikeOperateRequestDTO();
    invalidRequest.setBlogId(-1L);

    MvcResult result = mockMvc.perform(post("/api/blog/like-operate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(invalidRequest))
        .requestAttr("currUserId", 1L))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("blogId 不合法");
  }

  @Test
  @DisplayName("4. 点赞 - 动态不存在")
  void testLikeWithNonExistentBlog() throws Exception {
    when(blogService.likeOperate(any(Long.class), any(Long.class)))
      .thenThrow(new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已被删除"));

    MvcResult result = mockMvc.perform(post("/api/blog/like-operate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(likeRequest))
        .requestAttr("currUserId", 1L))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("动态不存在或已被删除");
  }

  @Test
  @DisplayName("5. 取消点赞 - 成功路径")
  void testUnlikeSuccess() throws Exception {
    BlogLikeOperateResponseDTO response = new BlogLikeOperateResponseDTO();
    response.setCurrentLikeCount(0);

    when(blogService.likeOperate(any(Long.class), any(Long.class))).thenReturn(response);

    MvcResult result = mockMvc.perform(post("/api/blog/like-operate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(likeRequest))
        .requestAttr("currUserId", 1L))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isZero();
    assertThat(apiResp.getData()).isNotNull();
  }
}
