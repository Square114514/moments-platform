package cn.szu.app.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.auth.PublicApi;
import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.SessionType;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.utils.TokenUtils;
import cn.szu.app.model.dto.blog.BlogBoardResponseDTO;
import cn.szu.app.model.dto.blog.BlogBoardResponseV2DTO;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.model.dto.blog.BlogDetailResponseDTO;
import cn.szu.app.model.dto.blog.BlogDetailResponseV2DTO;
import cn.szu.app.model.dto.blog.BlogLikeListResponseDTO;
import cn.szu.app.model.dto.blog.BlogLikeOperateRequestDTO;
import cn.szu.app.model.dto.blog.BlogLikeOperateResponseDTO;
import cn.szu.app.model.dto.blog.BlogPostRequestDTO;
import cn.szu.app.model.dto.blog.BlogPostRequestV2DTO;
import cn.szu.app.model.dto.blog.BlogPostRespDTO;
import cn.szu.app.model.dto.blog.BlogPostResponeseV2DTO;
import cn.szu.app.model.dto.blog.BlogSearchRequestDTO;
import cn.szu.app.model.dto.blog.BlogSearchResponseDTO;
import cn.szu.app.model.dto.blog.BlogUpdateRequestDTO;
import cn.szu.app.model.dto.blog.BlogUpdateResponeseDTO;
import cn.szu.app.model.dto.blog.MyBlogResponseDTO;
import cn.szu.app.model.dto.blog.MyBlogResponseV2DTO;
import cn.szu.app.model.dto.comment.CommentCreateRequestDTO;
import cn.szu.app.model.dto.comment.CommentCreateResponseDTO;
import cn.szu.app.model.dto.comment.CommentPageResponseDTO;
import cn.szu.app.model.dto.comment.CommentReplyPageResponseDTO;
import cn.szu.app.service.blog.BlogService;
import cn.szu.app.service.comment.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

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
    HttpServletRequest request,
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false, defaultValue = "time") String sort) {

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

    Long currUserId = resolveCurrUserIdOptional(request);
    BlogBoardResponseDTO data = blogService.getBlogBoard(page, size, sort, currUserId);
    return ApiResponse.ok(data);
  }

  /**
   * 获取动态看板 V2
   */
  @PublicApi
  @GetMapping("/v2/blogs")
  public ApiResponse<BlogBoardResponseV2DTO> getBlogBoardV2(
    HttpServletRequest request,
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false, defaultValue = "time") String sort
  ) {
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    if (!"time".equals(sort)) {
      sort = "time";
    }

    Long currUserId = resolveCurrUserIdOptional(request);
    BlogBoardResponseV2DTO data = blogService.getBlogBoardV2(page, size, sort, currUserId);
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

    MyBlogResponseDTO data = blogService.getMyBlogs(currUserId, page, size, sort);
    return ApiResponse.ok(data);
  }

  /**
   * 获取我的动态列表 V2
   */
  @GetMapping("/v2/my/blogs")
  public ApiResponse<MyBlogResponseV2DTO> getMyBlogsV2(
    @RequestAttribute("currUserId") Long currUserId,
    @RequestParam(required = false, defaultValue = "1") int page,
    @RequestParam(required = false, defaultValue = "10") int size,
    @RequestParam(required = false, defaultValue = "time") String sort
  ) {

    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    if (!"time".equals(sort)) {
      sort = "time";
    }

    MyBlogResponseV2DTO data = blogService.getMyBlogsV2(currUserId, page, size, sort);
    return ApiResponse.ok(data);
  }

  /**
   * 在指定动态下发表评论/回复
   */
  @PostMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentCreateResponseDTO> addComment(
    @RequestAttribute("currUserId") Long currUserId,
    @PathVariable("blogId") Long blogId,
    @RequestBody CommentCreateRequestDTO request
  ) {

    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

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

    Long replyToUserId = request.getReplyToUserId();
    if (replyToUserId != null && replyToUserId < 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "replyToUserId 不合法"
      );
    }

    CommentCreateResponseDTO dto = commentService.addComment(blogId, currUserId, request.getContent(), parentId, replyToUserId);
    return ApiResponse.ok(dto);
  }

  /**
   * 获取某条动态的评论列表（顶层分页 + 子回复预览）
   */
  @PublicApi
  @GetMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentPageResponseDTO> getCommentsByBlogId(
    @PathVariable("blogId") Long blogId,
    @RequestParam(value = "page", required = false, defaultValue = "1") int page,
    @RequestParam(value = "size", required = false, defaultValue = "10") int size,
    @RequestParam(value = "childPreviewSize", required = false, defaultValue = "3") int childPreviewSize
  ) {

    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    if (childPreviewSize < 0 || childPreviewSize > 10) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "childPreviewSize 需在 0~10 之间"
      );
    }

    CommentPageResponseDTO data = commentService.getCommentsByBlogId(blogId, page, size, childPreviewSize);
    return ApiResponse.ok(data);
  }

  /**
   * 分页获取某根评论下的子回复
   */
  @PublicApi
  @GetMapping("/comments/{rootCommentId}/replies")
  public ApiResponse<CommentReplyPageResponseDTO> getRepliesByRootCommentId(
    @PathVariable("rootCommentId") Long rootCommentId,
    @RequestParam(value = "page", required = false, defaultValue = "1") int page,
    @RequestParam(value = "size", required = false, defaultValue = "10") int size
  ) {
    if (rootCommentId == null || rootCommentId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "rootCommentId 不合法"
      );
    }
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    CommentReplyPageResponseDTO data = commentService.getRepliesByRootCommentId(rootCommentId, page, size);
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

    if (commentId == null || commentId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "commentId 不合法"
      );
    }

    boolean ok = commentService.deleteComment(commentId, currUserId);
    if (!ok) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "只能删除自己发表的评论或评论已不存在"
      );
    }

    return ApiResponse.ok();
  }

  /**
   * GET /api/blogs/{blogId}
   * 获取指定动态详情
   */
  @PublicApi
  @GetMapping("/blogs/{blogId}")
  public ApiResponse<BlogDetailResponseDTO> getBlogDetail(
    HttpServletRequest request,
    @PathVariable("blogId") Long blogId
  ) {

    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    Long currUserId = resolveCurrUserIdOptional(request);
    BlogDetailResponseDTO detail = blogService.getBlogDetail(blogId, currUserId);

    if (detail == null) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "动态不存在或已被删除"
      );
    }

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
    Long userId = (Long) request.getAttribute("currUserId");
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
    Long userId = (Long) request.getAttribute("currUserId");
    return ApiResponse.ok(blogService.updatePost(userId, blogId, dto));
  }

  /**
   * 点赞/取消点赞
   */
  @PostMapping("/blog/like-operate")
  public ApiResponse<BlogLikeOperateResponseDTO> likeOperate(
    HttpServletRequest request,
    @RequestBody @Valid BlogLikeOperateRequestDTO dto
  ) {
    Long currUserId = (Long) request.getAttribute("currUserId");
    if (currUserId == null || currUserId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "用户未登录"
      );
    }

    if (dto.getBlogId() == null || dto.getBlogId() <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    BlogLikeOperateResponseDTO response = blogService.likeOperate(currUserId, dto.getBlogId());
    return ApiResponse.ok(response);
  }

  /**
   * 获取动态的点赞用户列表
   */
  @GetMapping("/blog/like-list")
  public ApiResponse<BlogLikeListResponseDTO> getLikeList(
    @RequestParam(required = false) Long blogId,
    @RequestParam(required = false, defaultValue = "1") int page,
    @RequestParam(required = false, defaultValue = "10") int size
  ) {
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.PARAM_INVALID.getCode(),
        "blogId 不合法"
      );
    }

    BlogLikeListResponseDTO response = blogService.getLikeList(blogId, page, size);
    return ApiResponse.ok(response);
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
