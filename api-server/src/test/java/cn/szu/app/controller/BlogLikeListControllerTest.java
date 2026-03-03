package cn.szu.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import cn.szu.app.model.dto.blog.BlogLikeListResponseDTO;
import cn.szu.app.service.blog.BlogService;
import cn.szu.app.service.comment.CommentService;
import cn.szu.app.common.auth.TokenManager;

import java.util.List;

@ExtendWith(MockitoExtension.class)
@DisplayName("获取点赞用户列表控制器测试")
class BlogLikeListControllerTest {

  private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Mock
  private BlogService blogService;

  @Mock
  private CommentService commentService;

  @Mock
  private TokenManager tokenManager;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService, tokenManager))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();
  }

  @Test
  @DisplayName("1. 获取点赞用户列表 - 成功路径")
  void testGetLikeListSuccess() throws Exception {
    BlogLikeListResponseDTO.UserInfoDTO user1 = new BlogLikeListResponseDTO.UserInfoDTO();
    user1.setUserId(1001L);
    user1.setNickname("用户1");
    user1.setAvatar("avatar1.jpg");

    BlogLikeListResponseDTO.UserInfoDTO user2 = new BlogLikeListResponseDTO.UserInfoDTO();
    user2.setUserId(1002L);
    user2.setNickname("用户2");
    user2.setAvatar("avatar2.jpg");

    BlogLikeListResponseDTO response = new BlogLikeListResponseDTO();
    response.setUserList(List.of(user1, user2));
    response.setTotal(2L);

    when(blogService.getLikeList(any(Long.class), anyInt(), anyInt())).thenReturn(response);

    MvcResult result = mockMvc.perform(get("/api/blog/like-list")
        .param("blogId", "2001")
        .param("page", "1")
        .param("size", "10")
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isZero();
    assertThat(apiResp.getData()).isNotNull();
  }

  @Test
  @DisplayName("2. 获取点赞用户列表 - blogId 不合法")
  void testGetLikeListWithInvalidBlogId() throws Exception {
    MvcResult result = mockMvc.perform(get("/api/blog/like-list")
        .param("blogId", "-1")
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("blogId 不合法");
  }

  @Test
  @DisplayName("3. 获取点赞用户列表 - blogId 为 null")
  void testGetLikeListWithNullBlogId() throws Exception {
    MvcResult result = mockMvc.perform(get("/api/blog/like-list")
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("blogId 不合法");
  }

  @Test
  @DisplayName("4. 获取点赞用户列表 - 动态不存在")
  void testGetLikeListWithNonExistentBlog() throws Exception {
    when(blogService.getLikeList(any(Long.class), anyInt(), anyInt()))
      .thenThrow(new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已被删除"));

    MvcResult result = mockMvc.perform(get("/api/blog/like-list")
        .param("blogId", "9999")
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
    assertThat(apiResp.getMsg()).isEqualTo("动态不存在或已被删除");
  }

  @Test
  @DisplayName("5. 获取点赞用户列表 - 使用默认分页参数")
  void testGetLikeListWithDefaultParams() throws Exception {
    BlogLikeListResponseDTO response = new BlogLikeListResponseDTO();
    response.setUserList(List.of());
    response.setTotal(0L);

    when(blogService.getLikeList(any(Long.class), anyInt(), anyInt())).thenReturn(response);

    MvcResult result = mockMvc.perform(get("/api/blog/like-list")
        .param("blogId", "2001")
        .contentType(MediaType.APPLICATION_JSON))
      .andExpect(status().isOk())
      .andReturn();

    ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
    assertThat(apiResp.getCode()).isZero();
  }
}
