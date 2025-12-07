package cn.szu.app.controller;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.ErrorCode;
import cn.szu.app.model.dto.*;
import cn.szu.app.service.BlogService;
import cn.szu.app.service.CommentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BlogController {

  private final BlogService blogService;
  private final CommentService commentService;

  public BlogController(BlogService blogService,CommentService commentService) {
    this.blogService = blogService;
    this.commentService = commentService;
  }

  @GetMapping("/blogs")
  public ApiResponse<BlogBoardPageDTO> getBlogBoard(
    @RequestParam int page,
    @RequestParam int size,
    @RequestParam(required = false, defaultValue = "time") String sort) {

    // 1. 参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 2. sort 目前只支持 time
    if (!"time".equals(sort)) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "排序方式暂只支持 time"
      );
    }

    // 3. 调用服务层
    BlogBoardPageDTO data = blogService.getBlogBoard(page, size, sort);

    // 4. 成功返回
    return ApiResponse.ok(data);
  }

  @GetMapping("/my/blogs")
  public ApiResponse<MyBlogPageDTO> getMyBlogs(
    @RequestHeader(value = "Authorization", required = false) String authorization,
    @RequestParam(required = false, defaultValue = "1") int page,
    @RequestParam(required = false, defaultValue = "10") int size,
    @RequestParam(required = false, defaultValue = "time") String sort) {

    // 1. 校验是否登录（简单判断有无 Authorization 头；将来可以换成真正的鉴权）
    if (authorization == null || authorization.isBlank()) {
      return ApiResponse.fail(
        ErrorCode.UNAUTHORIZED.getCode(),
        ErrorCode.UNAUTHORIZED.getMsg()
      );
    }

    // 2. 参数校验
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }
    if (!"time".equals(sort)) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "排序方式暂只支持 time"
      );
    }

    // 3. TODO：从 token 里解析出 userId，这里先写死 1L
    Long currentUserId = 1L;

    // 4. 调用服务层
    MyBlogPageDTO data = blogService.getMyBlogs(currentUserId, page, size, sort);

    // 5. 返回成功
    return ApiResponse.ok(data);
  }

  @PostMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentDTO> addComment(
    @RequestHeader(value = "Authorization", required = false) String authorization,
    @PathVariable("blogId") Long blogId,
    @RequestBody CommentCreateRequest request
  ) {

    // 1. 校验登录
    if (authorization == null || authorization.isBlank()) {
      return ApiResponse.fail(
        ErrorCode.UNAUTHORIZED.getCode(),
        ErrorCode.UNAUTHORIZED.getMsg()
      );
    }

    // 2. 校验 blogId
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "blogId 不合法"
      );
    }

    // 3. 校验内容
    if (request.getContent() == null || request.getContent().trim().isEmpty()) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "评论内容不能为空"
      );
    }

    Long parentId = request.getParentId();
    if (parentId == null) parentId = 0L;
    if (parentId < 0) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "parentId 不合法"
      );
    }

    // 4. TODO：从 token 解析当前用户 ID，这里先写死 1L
    Long currentUserId = 1L;

    // 5. 调用服务层
    CommentDTO dto = commentService.addComment(blogId, currentUserId, request.getContent(), parentId);

    // 6. 返回成功
    return ApiResponse.ok(dto);
  }

  @GetMapping("/blogs/{blogId}/comments")
  public ApiResponse<CommentPageDTO> getCommentsByBlogId(
    @PathVariable("blogId") Long blogId,
    @RequestParam(value = "page", required = false, defaultValue = "1") int page,
    @RequestParam(value = "size", required = false, defaultValue = "10") int size) {

    // 1. blogId 校验
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "blogId 不合法"
      );
    }

    // 2. 分页参数校验：page>=1, 1<=size<=100
    if (page < 1 || size < 1 || size > 100) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "page 必须 >= 1 且 1 <= size <= 100"
      );
    }

    // 3. 调用服务层（内部按时间倒序）
    CommentPageDTO data = commentService.getCommentsByBlogId(blogId, page, size);

    // 4. 成功返回
    return ApiResponse.ok(data);
  }

  @DeleteMapping("/comments/{commentId}")
  public ApiResponse<Void> deleteComment(
    @RequestHeader(value = "Authorization", required = false) String authorization,
    @PathVariable("commentId") Long commentId
  ) {

    // 1. 检查是否登录
    if (authorization == null || authorization.isBlank()) {
      return ApiResponse.fail(
        ErrorCode.UNAUTHORIZED.getCode(),
        ErrorCode.UNAUTHORIZED.getMsg()
      );
    }

    // 2. 检查 commentId 合法性
    if (commentId == null || commentId <= 0) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "commentId 不合法"
      );
    }

    // 3. TODO: 从 token 中解析当前用户 ID，这里先写死 1L 用于课程作业
    Long currentUserId = 1L;

    // 4. 调用服务层执行删除
    boolean ok = commentService.deleteComment(commentId, currentUserId);
    if (!ok) {
      // 评论不存在，或者不是当前用户的评论，不能删除
      return ApiResponse.fail(
        ErrorCode.FORBIDDEN.getCode(),
        "只能删除自己发表的评论或评论已不存在"
      );
    }

    // 5. 删除成功，按接口说明 data 可以为 null
    return ApiResponse.ok();
  }

  /**
   * GET /api/blogs/{blogId}
   * 获取指定动态详情
   */
  @GetMapping("/blogs/{blogId}")
  public ApiResponse<BlogDetailDTO> getBlogDetail(@PathVariable("blogId") Long blogId) {

    // 1. 路径参数校验
    if (blogId == null || blogId <= 0) {
      return ApiResponse.fail(
        ErrorCode.BAD_REQUEST.getCode(),
        "blogId 不合法"
      );
    }

    // 2. 查询详情
    BlogDetailDTO detail = blogService.getBlogDetail(blogId);

    // 3. 动态不存在 / 已被删除
    if (detail == null) {
      return ApiResponse.fail(
        ErrorCode.NOT_FOUND.getCode(),
        "动态不存在或已被删除"
      );
    }

    // 4. 正常返回
    return ApiResponse.ok(detail);
  }

}
