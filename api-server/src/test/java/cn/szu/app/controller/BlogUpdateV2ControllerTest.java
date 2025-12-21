package cn.szu.app.controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.interceptor.UserAuthInterceptor;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.blog.BlogUpdateRequestDTO;
import cn.szu.app.model.dto.blog.BlogUpdateResponeseDTO;
import cn.szu.app.service.blog.BlogService;
import cn.szu.app.service.comment.CommentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class BlogUpdateV2ControllerTest {

  private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Mock private CommentService commentService;


  private TokenManager tokenManager;
  private BlogService blogService;

  private final AtomicReference<Object[]> updatePostArgs = new AtomicReference<>();

  @BeforeEach
  void setUp() {
    tokenManager = Mockito.mock(TokenManager.class);
    Mockito.lenient().when(tokenManager.getSession("good-token"))
      .thenReturn(new SessionInfo(1L, SessionType.USER));

    blogService = Mockito.mock(BlogService.class, invocation -> {
      if (!"updatePost".equals(invocation.getMethod().getName())) {
        return Mockito.RETURNS_DEFAULTS.answer(invocation);
      }

      Object[] args = invocation.getArguments();
      if (args.length != 3) {
        throw new AssertionError(
          "BlogService.updatePost should be called with (userId, blogId, dto), but args length was: " + args.length);
      }

      updatePostArgs.set(args);

      Long blogId = (Long) args[1];
      BlogUpdateRequestDTO dto = (BlogUpdateRequestDTO) args[2];

      BlogUpdateResponeseDTO resp = new BlogUpdateResponeseDTO();
      resp.setBlogId(blogId);
      resp.setContent(dto == null ? null : dto.getContent());
      resp.setUpdatedTime("2025-12-17 00:10:00");
      setIsEdited(resp, true);
      return resp;
    });

    mockMvc = MockMvcBuilders.standaloneSetup(new BlogController(blogService, commentService,tokenManager))
      .addInterceptors(new UserAuthInterceptor(tokenManager))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();
  }

  @Test
  void patchUpdateBlog_success_shouldCallServiceWithBlogId_andReturnOk() throws Exception {
    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("updated text");

    mockMvc.perform(
        patch("/api/v2/blog/{blogId}", 1001)
          .header("Authorization", "Bearer good-token")
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(req)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(0))
      .andExpect(jsonPath("$.data.blogId").value(1001))
      .andExpect(jsonPath("$.data.content").value("updated text"))
      .andExpect(jsonPath("$.data.updatedTime").isNotEmpty())
      .andExpect(jsonPath("$.data.isEdited").value(true));

    Object[] args = updatePostArgs.get();
    assertNotNull(args, "updatePost should be called");
    assertEquals(3, args.length, "updatePost should receive (userId, blogId, dto)");
    assertEquals(1L, args[0], "first argument should be userId");
    assertEquals(1001L, args[1], "second argument should be blogId");
    assertEquals("updated text", ((BlogUpdateRequestDTO) args[2]).getContent());
  }

  @Test
  void patchUpdateBlog_missingAuth_shouldReturnUnauthorized_andNotCallService() throws Exception {
    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("updated text");

    mockMvc.perform(
        patch("/api/v2/blog/{blogId}", 1001)
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(req)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));

    assertNull(updatePostArgs.get(), "updatePost should not be called");
  }

  @Test
  void patchUpdateBlog_blankContent_shouldReturnParamInvalid_andNotCallService() throws Exception {
    BlogUpdateRequestDTO req = new BlogUpdateRequestDTO();
    req.setContent("");

    mockMvc.perform(
        patch("/api/v2/blog/{blogId}", 1001)
          .header("Authorization", "Bearer good-token")
          .contentType(MediaType.APPLICATION_JSON)
          .content(objectMapper.writeValueAsString(req)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));

    assertNull(updatePostArgs.get(), "updatePost should not be called");
  }

  private static void setIsEdited(BlogUpdateResponeseDTO resp, boolean value) {
    try {
      Field f = BlogUpdateResponeseDTO.class.getDeclaredField("isEdited");
      f.setAccessible(true);
      Class<?> type = f.getType();
      if (type == boolean.class || type == Boolean.class) {
        f.set(resp, value);
      } else if (type == String.class) {
        f.set(resp, Boolean.toString(value));
      } else if (type == int.class || type == Integer.class) {
        f.set(resp, value ? 1 : 0);
      } else {
        throw new IllegalStateException("Unsupported isEdited type: " + type.getName());
      }
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }
  }
}
