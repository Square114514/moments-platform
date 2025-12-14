package cn.szu.app.service;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.*;
import cn.szu.app.model.dto.*;
import cn.szu.app.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.http.HttpClient;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BlogServiceImpl implements BlogService {

  // JDK 17：HttpClient 静态常量（线程安全，复用连接池）
  private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(5))
          .followRedirects(HttpClient.Redirect.NORMAL)
          .build();

  private final BlogMapper blogMapper;
  private final CommentMapper commentMapper;
  private final UserMapper userMapper;
  private final MediaMapper mediaMapper;
  private final BlogMediaMapper blogMediaMapper;

  public BlogServiceImpl(BlogMapper blogMapper,
                         CommentMapper commentMapper,
                         UserMapper userMapper, MediaMapper mediaMapper, BlogMediaMapper blogMediaMapper) {
    this.blogMapper = blogMapper;
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
    this.mediaMapper = mediaMapper;
    this.blogMediaMapper = blogMediaMapper;
  }

  // ===== 工具方法：时间格式化 =====
  private static final DateTimeFormatter TIME_FMT =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private static String formatTime(Object time) {
    if (time == null) return null;
    if (time instanceof LocalDateTime ldt) {
      return ldt.format(TIME_FMT);
    }
    if (time instanceof Timestamp ts) {
      return ts.toLocalDateTime().format(TIME_FMT);
    }
    return time.toString();
  }

  /**
   * 批量查询博客对应的图片 URL 列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的图片 URL 列表
   */
  private Map<Long, List<String>> queryImagesByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    // 1) 查询 blog_media 关联表，按 sortOrder 升序
    LambdaQueryWrapper<BlogMediaEntity> bmQw = new LambdaQueryWrapper<>();
    bmQw.in(BlogMediaEntity::getBlogId, blogIds)
      .orderByAsc(BlogMediaEntity::getSortOrder);
    List<BlogMediaEntity> blogMediaList = blogMediaMapper.selectList(bmQw);
    if (blogMediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    // 2) 收集所有 mediaId
    Set<Long> mediaIds = blogMediaList.stream()
      .map(BlogMediaEntity::getMediaId)
      .collect(Collectors.toSet());

    // 3) 一次性查 media 表
    List<MediaEntity> mediaList = mediaMapper.selectBatchIds(mediaIds);
    if (mediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<Long, MediaEntity> mediaMap = mediaList.stream()
      .collect(Collectors.toMap(MediaEntity::getMediaId, m -> m));

    // 4) 组装 blogId -> List<imageUrl>
    Map<Long, List<String>> result = new HashMap<>();
    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) {
        continue;
      }

      String url = media.getMediaPath();
      if (url == null || url.isBlank()) {
        continue;
      }
      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>())
        .add(url);
    }

    return result;
  }


  // ===== 1. 公共动态看板 /api/blogs =====
  @Override
  public BlogBoardPageDTO getBlogBoard(int page, int size, String sort) {

    // 1) 分页查询 blog 表（仅已发布、未删除）
    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(BlogEntity::getStatus, BlogStatus.PUBLISHED)        // 1=已发布
      .eq(BlogEntity::getIsDeleted, 0);    // 未软删

    // sort 目前只有 time
    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    if (blogs.isEmpty()) {
      BlogBoardPageDTO dto = new BlogBoardPageDTO();
      dto.setBlogList(Collections.emptyList());
      dto.setPage(page);
      dto.setSize(size);
      dto.setTotal(0L);
      return dto;
    }

    List<Long> blogIds = blogs.stream()
      .map(BlogEntity::getBlogId)
      .collect(Collectors.toList());
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);

    // 2) 批量查用户信息 -> AuthorDTO
    Set<Long> userIds = blogs.stream()
      .map(BlogEntity::getUserId)
      .collect(Collectors.toSet());

    List<UserEntity> userList = userMapper.selectBatchIds(userIds);
    Map<Long, AuthorDTO> authorMap = userList.stream()
      .collect(Collectors.toMap(
        UserEntity::getUserId,
        this::toAuthorDTO
      ));

    // 3) 逐个统计评论数（status=1, is_deleted=0）
    Map<Long, Integer> commentCountMap = new HashMap<>();
    for (BlogEntity blog : blogs) {
      LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
      cqw.eq(CommentEntity::getBlogId, blog.getBlogId())
        .eq(CommentEntity::getStatus, 1)
        .eq(CommentEntity::getIsDeleted, 0);
      long count = commentMapper.selectCount(cqw);
      commentCountMap.put(blog.getBlogId(), (int) count);
    }

    // 4) 组装 BlogBoardItemDTO 列表
    List<BlogBoardItemDTO> items = blogs.stream()
      .map(blog -> {
        BlogBoardItemDTO dto = new BlogBoardItemDTO();
        dto.setBlogId(blog.getBlogId());
        dto.setContent(blog.getContent());
        dto.setPublishTime(formatTime(blog.getPublishTime()));
        dto.setCommentCount(
          commentCountMap.getOrDefault(blog.getBlogId(), 0)
        );
        dto.setAuthor(authorMap.get(blog.getUserId()));
        dto.setImages(
          imagesMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
        );
        return dto;
      })
      .collect(Collectors.toList());

    // 5) 组装分页结果
    BlogBoardPageDTO pageDTO = new BlogBoardPageDTO();
    pageDTO.setBlogList(items);
    pageDTO.setPage((int) resultPage.getCurrent());
    pageDTO.setSize((int) resultPage.getSize());
    pageDTO.setTotal(resultPage.getTotal());
    return pageDTO;
  }

  // ===== 2. 我的动态 /api/my/blogs =====
  @Override
  public MyBlogPageDTO getMyBlogs(Long userId, int page, int size, String sort) {

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(BlogEntity::getUserId, userId)
      .eq(BlogEntity::getIsDeleted, 0);

    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();
    if (blogs.isEmpty()) {
      MyBlogPageDTO dto = new MyBlogPageDTO();
      dto.setBlogList(Collections.emptyList());
      dto.setPage(page);
      dto.setSize(size);
      dto.setTotal(0L);
      return dto;
    }

    List<Long> blogIds = blogs.stream()
      .map(BlogEntity::getBlogId)
      .collect(Collectors.toList());
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);

    // 统计每条动态的评论数
    Map<Long, Integer> commentCountMap = new HashMap<>();
    for (BlogEntity blog : blogs) {
      LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
      cqw.eq(CommentEntity::getBlogId, blog.getBlogId())
        .eq(CommentEntity::getStatus, 1)
        .eq(CommentEntity::getIsDeleted, 0);
      long count = commentMapper.selectCount(cqw);
      commentCountMap.put(blog.getBlogId(), (int) count);
    }

    // 组装 MyBlogItemDTO 列表
    List<MyBlogItemDTO> items = blogs.stream()
      .map(blog -> {
        MyBlogItemDTO dto = new MyBlogItemDTO();
        dto.setBlogId(blog.getBlogId());
        dto.setContent(blog.getContent());
        dto.setPublishTime(formatTime(blog.getPublishTime()));
        dto.setCommentCount(
          commentCountMap.getOrDefault(blog.getBlogId(), 0)
        );
        dto.setImages(
          imagesMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
        );
        return dto;
      })
      .collect(Collectors.toList());

    MyBlogPageDTO pageDTO = new MyBlogPageDTO();
    pageDTO.setBlogList(items);
    pageDTO.setPage((int) resultPage.getCurrent());
    pageDTO.setSize((int) resultPage.getSize());
    pageDTO.setTotal(resultPage.getTotal());
    return pageDTO;
  }

  // ===== 3. 动态详情 /api/blogs/{blogId} =====
  @Override
  public BlogDetailDTO getBlogDetail(Long blogId) {
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || blog.getIsDeleted().equals(1)) {
      return null;
    }
    // 作者信息
    UserEntity user = userMapper.selectById(blog.getUserId());
    AuthorDTO authorDTO = user != null ? toAuthorDTO(user) : null;

    // 评论总数
    LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
    cqw.eq(CommentEntity::getBlogId, blogId)
      .eq(CommentEntity::getStatus, 1)
      .eq(CommentEntity::getIsDeleted, 0);
    long commentCount = commentMapper.selectCount(cqw);

    BlogDetailDTO dto = new BlogDetailDTO();
    dto.setBlogId(blog.getBlogId());
    dto.setContent(blog.getContent());
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(List.of(blogId));
    dto.setImages(
      imagesMap.getOrDefault(blogId, Collections.emptyList())
    );
    dto.setAuthor(authorDTO);
    dto.setAuthor(authorDTO);
    dto.setCommentCount((int) commentCount);
    dto.setPublishTime(formatTime(blog.getPublishTime()));

    return dto;
  }

  @Override
  public BlogPostRespDTO postBlog(HttpServletRequest request, BlogPostRequestDTO dto) {

    BlogEntity blog = new BlogEntity();
    blog.setUserId((Long) request.getAttribute("currUserId"));
    blog.setContent(dto.getContent());
    blog.setPublishTime(LocalDateTime.now());
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0); // 0 - 未删除

    int blogInsertCount = blogMapper.insert(blog);
    // 校验插入结果
    if (blogInsertCount != 1) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(),"动态发布失败，请重试");
    }

    if (dto.getImageIdList() != null && dto.getImageIdList().length > 0) {

      if (dto.getImageIdList().length > 9) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(),"单次发布博客最多可关联9张图片");
      }

      int sortOrder = 1; // 图片排序序号
      for (Long imageId : dto.getImageIdList()) {

        if (imageId == null || imageId <= 0) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片ID不合法：" + imageId);
        }

        MediaEntity media = mediaMapper.selectById(imageId);
        if(media == null) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片不存在");
        }

        if (media.getUploaderId() == null || media.getUploaderId() <= 0 || !media.getUploaderId().equals(blog.getUserId())) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "存在非本人的图片ID，发布失败");
        }

        // 构建博客-媒体关联表数据
        BlogMediaEntity blogMedia = new BlogMediaEntity();
        blogMedia.setBlogId(blog.getBlogId());
        blogMedia.setMediaId(imageId);
        blogMedia.setSortOrder(sortOrder);
        try{
          blogMediaMapper.insert(blogMedia);
        }catch (Exception e){
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片关联失败，发布失败");
        }
        sortOrder++; // 序号自增

      }
    }

    BlogPostRespDTO resp = new BlogPostRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(blog.getStatus());
    resp.setPublishTime(formatTime(blog.getPublishTime()));

    return resp;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogDeleteRespDTO deleteBlog(Long userId, Long blogId) {

    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || blog.getIsDeleted().equals(1)) {
      throw new BusinessException(1001, "动态不存在或已删除");
    }

    if (!blog.getUserId().equals(userId)) {
      throw new BusinessException(1001, "用户没有删除该动态的权限");
    }

    LambdaUpdateWrapper<BlogEntity> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(BlogEntity::getBlogId, blogId)
      .set(BlogEntity::getIsDeleted, 1) // 或1（根据字段类型）
      .set(BlogEntity::getStatus, BlogStatus.DELETED)
      .set(BlogEntity::getUpdateTime, LocalDateTime.now());
    blogMapper.update(null, updateWrapper); // 注意第一个参数为null

    //级联逻辑删除关联评论
    LambdaUpdateWrapper<CommentEntity> commentWrapper = new LambdaUpdateWrapper<>();
    commentWrapper.eq(CommentEntity::getBlogId, blogId)
      .set(CommentEntity::getIsDeleted, 1)
      .set(CommentEntity::getStatus, 0)
      .set(CommentEntity::getUpdateTime, LocalDateTime.now()); // 评论也需更新时间
    commentMapper.update(null, commentWrapper);

//    //删除媒体
//    UpdateWrapper<MediaEntity> mediaWrapper = new UpdateWrapper<>();
//    mediaWrapper.set("is_deleted", 1)
//            .eq("blog_id", blogId)
//            .eq("is_deleted", 0);
//    MediaEntity media = new MediaEntity();
//    mediaMapper.update(media, mediaWrapper);

    BlogDeleteRespDTO resp = new BlogDeleteRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(BlogStatus.DELETED);

    return resp;
  }


  // ===== 把 UserEntity 转成 AuthorDTO 的小工具 =====
  private AuthorDTO toAuthorDTO(UserEntity user) {
    AuthorDTO dto = new AuthorDTO();
    dto.setUserId(user.getUserId());
    dto.setNickname(user.getNickname());
    // 这里根据你的字段名改，比如 avatar / avatarUrl
    dto.setAvatar(user.getAvatar());
    return dto;
  }

}
