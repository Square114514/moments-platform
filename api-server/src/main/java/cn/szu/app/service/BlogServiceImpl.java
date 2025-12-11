package cn.szu.app.service;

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

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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
    wrapper.eq(BlogEntity::getStatus, 1)        // 1=已发布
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
  @Transactional(rollbackFor = Exception.class)
  public BlogPostRespDTO postBlog(HttpServletRequest request, BlogPostRequestDTO dto) {

    BlogEntity blog = new BlogEntity();
    blog.setUserId((Long) request.getAttribute("currUserId"));
    blog.setContent(dto.getContent());
    blog.setCreateTime(LocalDateTime.now());
    blog.setPublishTime(LocalDateTime.now());
    blog.setStatus(1);
    blog.setIsDeleted(0);

    blogMapper.insert(blog);

    if (dto.getImages() != null && dto.getImages().length > 0) {
      String baseUrl = request.getScheme() + "://" + request.getServerName();
      int port = request.getServerPort();
      if (port != 80 && port != 443) {
        baseUrl += ":" + port;
      }

      int sortOrder = 1; // 图片排序序号
      for (String rawImageUrl : dto.getImages()) {
        // 跳过空URL，避免无效解析
        String imageUrlStr = rawImageUrl == null ? null : rawImageUrl.trim();
        if (imageUrlStr == null || imageUrlStr.isEmpty()) {
          continue;
        }

        // 构建媒体实体并解析图片信息
        MediaEntity media = new MediaEntity();
        media.setUploaderId(blog.getUserId());
        media.setMediaType(1); // 1=图片
        media.setMediaPath(imageUrlStr);

        try {
          // 核心：纯JDK解析图片大小、宽高、格式
          String urlForParse = imageUrlStr.startsWith("http")
            ? imageUrlStr
            : baseUrl + (imageUrlStr.startsWith("/") ? imageUrlStr : "/" + imageUrlStr);
          ImageMetaInfo imageMetaInfo = parseImageMeta(urlForParse);
          media.setFileSize(imageMetaInfo.fileSize()); // 图片大小（字节）
          media.setWidth(imageMetaInfo.width());       // 宽度
          media.setHeight(imageMetaInfo.height());     // 高度
          media.setFileFormat(imageMetaInfo.format()); // 图片格式（jpg/png等）

          // 插入媒体表并回填ID
          mediaMapper.insert(media);

          // 3. 构建博客-媒体关联表数据
          BlogMediaEntity blogMedia = new BlogMediaEntity();
          blogMedia.setBlogId(blog.getBlogId());
          blogMedia.setMediaId(media.getMediaId());
          blogMedia.setSortOrder(sortOrder);
          blogMediaMapper.insert(blogMedia);

          sortOrder++; // 序号自增
        } catch (Exception e) {
          // 可根据业务选择：抛出异常/跳过该图片/记录日志
          throw new RuntimeException("解析图片[" + imageUrlStr + "]失败：" + e.getMessage(), e);
        }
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
      .set(BlogEntity::getStatus, 4)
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
    resp.setStatus(4);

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

  /**
   * JDK 17：解析图片元信息（使用HttpClient替代HttpURLConnection）
   * @param imageUrl 图片URL
   * @return 密封的图片元信息
   * @throws IOException          IO异常
   * @throws InterruptedException 线程中断异常
   */
  protected ImageMetaInfo parseImageMeta(String imageUrl) throws IOException, InterruptedException {
    // 构建HTTP请求（JDK 17：简洁的HttpRequest构建）
    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(imageUrl))
            .timeout(Duration.ofSeconds(5)) // 读取超时5秒
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .GET()
            .build();

    // 发送请求并获取字节流（JDK 17：HttpResponse.BodyHandlers.ofByteArray()）
    HttpResponse<byte[]> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray());

    // 校验响应状态（JDK 17：增强switch表达式）
    if (response.statusCode() != 200) {
      throw new IOException();
    }

    byte[] imageBytes = response.body();
    if (imageBytes == null || imageBytes.length == 0) {
      throw new IOException();
    }

    // 解析宽高（JDK 17：try-with-resources 自动关闭ByteArrayInputStream）
    try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
      BufferedImage bufferedImage = ImageIO.read(bais);
      if (bufferedImage == null) {
        throw new IOException();
      }

      // 解析图片格式（JDK 17：简化switch表达式）
      String format = resolveImageFormat(imageUrl, imageBytes);

      // 返回密封类实例（JDK 17：record 简化数据载体）
      return new ImageMetaInfo((long) imageBytes.length, bufferedImage.getWidth(), bufferedImage.getHeight(), format);
    }
  }

  /**
   * JDK 17：解析图片格式（URL后缀 + 魔数兜底）
   */
  private String resolveImageFormat(String imageUrl, byte[] imageBytes) {
    // 1. 从URL后缀解析
    String lowerUrl = imageUrl.toLowerCase();
    int lastDot = lowerUrl.lastIndexOf('.');
    if (lastDot > 0 && lastDot < lowerUrl.length() - 1) {
      String suffix = lowerUrl.substring(lastDot + 1);
      return switch (suffix) {
        case "jpg", "jpeg", "png", "gif", "bmp", "webp" -> suffix;
        default -> resolveFormatByMagicNumber(imageBytes);
      };
    }

    // 2. 魔数兜底
    return resolveFormatByMagicNumber(imageBytes);
  }

  /**
   * JDK 17：通过魔数（Magic Number）解析图片格式
   */
  private String resolveFormatByMagicNumber(byte[] imageBytes) {
    if (imageBytes.length < 4) {
      return "unknown";
    }

    // JDK 17：简化字节转16进制（无第三方工具）
    String hexHeader = bytesToHex(imageBytes, 4);
    return switch (hexHeader) {
      case "89504E47" -> "png";
      case "FFD8FFE0", "FFD8FFE1", "FFD8FFE2" -> "jpg";
      case "47494638" -> "gif";
      case "424D" -> "bmp"; // BMP前2字节
      case "52494646" -> "webp"; // WEBP前4字节
      default -> "unknown";
    };
  }

  /**
   * JDK 17：字节数组转16进制字符串（精简实现）
   */
  private String bytesToHex(byte[] bytes, int length) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < Math.min(length, bytes.length); i++) {
      sb.append(String.format("%02X", bytes[i]));
    }
    return sb.toString();
  }

  /**
   * JDK 17：密封类（Sealed Class）+ Record 简化数据载体
   * 限制只能被当前包内类继承，增强类型安全
   */
  sealed interface ImageMeta permits ImageMetaInfo {
    String format();
  }

  /**
   * JDK 17：Record 自动生成getter、equals、hashCode等，简化数据封装
   */
  protected record ImageMetaInfo(Long fileSize, int width, int height, String format) implements ImageMeta {}
}
