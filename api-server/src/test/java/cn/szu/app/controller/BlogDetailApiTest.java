package cn.szu.app.controller;

import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.model.entity.BlogEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // 关掉 Spring Security 的 filter，只保留你自己的拦截器
class BlogDetailApiTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private TokenManager tokenManager;

  @Autowired
  private BlogMapper blogMapper;

  private static final String TEST_TOKEN = "test-user-token";
  private static final long TEST_USER_ID = 1L;

  // 用来保存每次插入的测试 blog 的 id
  private Long existingBlogId;

  // 防止每个测试方法重复塞同一个 token
  private static boolean tokenInitialized = false;

  @BeforeEach
  void setUp() {
    // 1. 准备登录态（token -> userId）
    if (!tokenInitialized) {
      tokenManager.storeUserToken(TEST_TOKEN, TEST_USER_ID);
      tokenInitialized = true;
    }

    // 2. 每次测试前插入一条“存在且未删除”的动态
    BlogEntity blog = new BlogEntity();
    // 不设置 blogId，交给 MyBatis-Plus 或数据库自增
    blog.setUserId(TEST_USER_ID);
    blog.setContent("JUnit 测试用动态内容");
    blog.setStatus(1); // 1 一般表示已发布（根据你业务来）
    LocalDateTime now = LocalDateTime.now();
    blog.setCreateTime(now);
    blog.setPublishTime(now);
    blog.setUpdateTime(now);
    // 这里改成 Boolean 类型
    blog.setIsDeleted(Boolean.FALSE); // 或 blog.setIsDeleted(false);

    blogMapper.insert(blog);
    existingBlogId = blog.getBlogId(); // 插入后会回填主键
  }

  /** 正常获取详情（前提：已登录） */
  @Test
  void getBlogDetail_success() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", existingBlogId)
          .header("Authorization", "Bearer " + TEST_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.OK.getCode()))
      // 注意这里用 existingBlogId，而不是写死 1
      .andExpect(jsonPath("$.data.blogId").value(existingBlogId.intValue()));
  }

  /** blogId 非法（前提：已登录） */
  @Test
  void getBlogDetail_invalidBlogId_shouldFail() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", 0L)
          .header("Authorization", "Bearer " + TEST_TOKEN)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
  }

  /** 不带 token 时应该返回未登录 */
  @Test
  void getBlogDetail_withoutToken_shouldReturnUnauthorized() throws Exception {
    mockMvc.perform(
        get("/api/blogs/{blogId}", existingBlogId)
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.code").value(ErrorCode.UNAUTHORIZED.getCode()));
  }
}
