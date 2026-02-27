package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.auth.PublicApi;
import cn.szu.app.common.utils.TokenUtils;
import cn.szu.app.model.dto.blog.*;
import cn.szu.app.model.dto.comment.CommentCreateRequestDTO;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.service.blog.BlogService;
import cn.szu.app.service.comment.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BlogController {

  private final BlogService blogService;
  private final CommentService commentService;
  private final TokenManager tokenManager;

  public BlogController(BlogService blogService, CommentService commentService, TokenManager tokenManager) {
    this.blogService = blogService;
    this.commentService = commentService;
    this.tokenManager = tokenManager;
  }
  private Long resolveCurrUserIdOptional(HttpServletRequest request) {
    String authHeader = request.getHeader("Authorization");
    String token = TokenUtils.resolveBearerToken(authHeader);
    if (token == null) return null;

    SessionInfo session = tokenManager.getSession(token);
    if (session == null || session.getType() != SessionType.USER) return null;

    return session.getSubjectId();
  }

  /**
   * 获取朋友圈看板
   */
  @PublicApi
  @GetMapping("/blogs")
  public ApiResponse<BlogBoardResponseDTO> getBlogBoard(
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false, defaultValue = "time") String sort) {

    // 1. 参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 2. sort 目前只支持 time
    if (!"time".equals(sort)) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "排序方式暂只支持 time"
      );
    }

    // 3. 调用服务层
    BlogBoardResponseDTO data = blogService.getBlogBoard(page, size, sort);

    // 4. 成功返回
    return ApiResponse.ok(data);
  }

  /**
   * 获取动态看板的数据V2
   */
  @PublicApi
  @GetMapping("/v2/blogs")
  public ApiResponse<BlogBoardResponseV2DTO> getBlogBoardV2(
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false, defaultValue = "time") String sort
  ) {

    // 1. 参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 2. sort：本迭代仅实现 time，其它取值暂不处理 -> 按 time 处理
    if (!"time".equals(sort)) {
      sort = "time";
    }

    // 3. 调用服务层
    BlogBoardResponseV2DTO data = blogService.getBlogBoardV2(page, size, sort);

    // 4. 成功返回
    return ApiResponse.ok(data);
  }




  /**
   * 获取我的动态列表
   */
  @GetMapping("/my/blogs")
  public ApiResponse<MyBlogResponseDTO> getMyBlogs(
    @RequestAttribute("currUserId") Long currUserId,
    @RequestParam(required = false, defaultValue = "1") int page,
    @RequestParam(required = false, defaultValue = "10") int size,
    @RequestParam(required = false, defaultValue = "time") String sort) {

    // 1. 参数校验
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }
    if (!"time".equals(sort)) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "排序方式暂只支持 time"
      );
    }

    // 2. 直接用拦截器塞进来的 currUserId
    MyBlogResponseDTO data = blogService.getMyBlogs(currUserId, page, size, sort);

    // 3. 返回成功
    return ApiResponse.ok(data);
  }

  /**
   * 获取我的动态列表V2
   */
  @GetMapping("/v2/my/blogs")
  public ApiResponse<MyBlogResponseV2DTO> getMyBlogsV2(
    @RequestAttribute("currUserId") Long currUserId,
    @RequestParam(required = false, defaultValue = "1") int page,
    @RequestParam(required = false, defaultValue = "10") int size,
    @RequestParam(required = false, defaultValue = "time") String sort
  ) {

    // 1. 参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 2. sort：本迭代只需支持按发布时间倒序，非 time 按 time 处理
    if (!"time".equals(sort)) {
      sort = "time";
    }

    // 3. 直接用拦截器塞进来的 currUserId
    MyBlogResponseV2DTO data = blogService.getMyBlogsV2(currUserId, page, size, sort);

    // 4. 返回成功
    return ApiResponse.ok(data);
  }











  /**
   * 在指定动态下发表评论
   */
  @PostMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentCreateResponseDTO> addComment(
    @RequestAttribute("currUserId") Long currUserId,
    @PathVariable("blogId") Long blogId,
    @RequestBody CommentCreateRequestDTO request
  ) {

    // 1. 校验 blogId
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    // 2. 校验内容
    if (request.getContent() == null || request.getContent().trim().isEmpty()) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "评论内容不能为空"
      );
    }

    Long parentId = request.getParentId();
    if (parentId == null) parentId = 0L;
    if (parentId < 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "parentId 不合法"
      );
    }

    // 3. 直接用 currUserId
    CommentCreateResponseDTO dto = commentService.addComment(blogId, currUserId, request.getContent(), parentId);

    // 4. 返回成功
    return ApiResponse.ok(dto);
  }


  /**
   * 获取某条动态的评论列表
   */
  @PublicApi
  @GetMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentPageResponseDTO> getCommentsByBlogId(
    @PathVariable("blogId") Long blogId,
    @RequestParam(value = "page", required = false, defaultValue = "1") int page,
    @RequestParam(value = "size", required = false, defaultValue = "10") int size) {

    // 1. blogId 校验
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    // 2. 分页参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 3. 调用服务层（内部按时间倒序）
    CommentPageResponseDTO data = commentService.getCommentsByBlogId(blogId, page, size);

    // 4. 成功返回
    return ApiResponse.ok(data);
  }

  /**
   * 删除评论（仅限本人）
   */
  @DeleteMapping("/comments/{commentId}")
  public ApiResponse<Void> deleteComment(
    @RequestAttribute("currUserId") Long currUserId,
    @PathVariable("commentId") Long commentId
  ) {

    // 1. 检查 commentId 合法性
    if (commentId == null || commentId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "commentId 不合法"
      );
    }

    // 2. 使用 currUserId 执行删除
    boolean ok = commentService.deleteComment(commentId, currUserId);
    if (!ok) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "只能删除自己发表的评论或评论已不存在"
      );
    }

    // 3. 删除成功
    return ApiResponse.ok();
  }


  /**
   * GET /api/blogs/{blogId}
   * 获取指定动态详情
   */
  @PublicApi
  @GetMapping("/blogs/{blogId}")
  public ApiResponse<BlogDetailResponseDTO> getBlogDetail(@PathVariable("blogId") Long blogId) {

    // 1. 路径参数校验
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    // 2. 查询详情
    BlogDetailResponseDTO detail = blogService.getBlogDetail(blogId);

    // 3. 动态不存在 / 已被删除
    if (detail == null) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "动态不存在或已被删除"
      );
    }

    // 4. 正常返回
    return ApiResponse.ok(detail);
  }

  /**
   * GET /api/v2/blogs/{blogId}
   * 获取指定动态详情V2（公开接口，canEdit 依赖登录态）
   */
  @PublicApi
  @GetMapping("/v2/blogs/{blogId}")
  public ApiResponse<BlogDetailResponseV2DTO> getBlogDetailV2(
    HttpServletRequest request,
    @PathVariable("blogId") Long blogId
  ) {
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), "blogId 不合法");
    }

    // controller 里直接解析 Bearer token -> currUserId
    Long currUserId = resolveCurrUserIdOptional(request);
    BlogDetailResponseV2DTO dto = blogService.getBlogDetailV2(blogId, currUserId);

    if (dto == null) {
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已被删除");
    }
    return ApiResponse.ok(dto);

  }

  /**
   * 发布动态
   */
  @PostMapping("/blogs")
  public ApiResponse<BlogPostRespDTO> createBlogPost(HttpServletRequest request, @RequestBody BlogPostRequestDTO dto) {
    return ApiResponse.ok(blogService.postBlog(request, dto));
  }

  @DeleteMapping("/blogs/{blogId}")
  public ApiResponse<BlogDeleteRespDTO> deleteBlog(HttpServletRequest request, @PathVariable("blogId") Long blogId) {
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    BlogDeleteRespDTO dto = blogService.deleteBlog((Long) request.getAttribute("currUserId"), blogId);

    return ApiResponse.ok(dto);
  }

  /**
   * 发布动态V2
   */
  @PostMapping("/v2/blogs")
  public ApiResponse<BlogPostResponeseV2DTO> createBlogPostV2(HttpServletRequest request, @RequestBody @Valid BlogPostRequestV2DTO dto) {
    Long userId = (Long)request.getAttribute("currUserId");
    return ApiResponse.ok(blogService.postBlogV2(userId, dto));
  }

  /**
   * 修改动态V2
   * 当前版本仅支持修改纯文本，暂不支持修改媒体
   */
  @PatchMapping("/v2/blog/{blogId}")
  public ApiResponse<BlogUpdateResponeseDTO> updateBlog(
              HttpServletRequest request,
              @PathVariable("blogId") Long blogId,
              @RequestBody @Valid BlogUpdateRequestDTO dto
  ) {
    Long userId = (Long)request.getAttribute("currUserId");
    return ApiResponse.ok(blogService.updatePost(userId, blogId, dto));
  }

  /**
   * 模糊搜索动态
   */
  @PublicApi
  @GetMapping("/blogs-search")
  public ApiResponse<BlogSearchResponseDTO> searchBlog(@RequestBody @Valid BlogSearchRequestDTO dto) {
    return ApiResponse.ok(blogService.searchBlog(dto));
  }

}
