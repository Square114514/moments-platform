package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.*;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.common.utils.UrlGenerator;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.*;
import cn.szu.app.model.converter.blog.BlogConverter;
import cn.szu.app.model.dto.blog.*;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.entity.*;
import cn.szu.app.service.blog.BlogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * BlogServiceImpl
 * 动态（朋友圈）核心业务实现：
 * 1) 公共看板（v1 / v2）
 * 2) 我的动态
 * 3) 动态详情（v1 / v2）
 * 4) 发布动态（v1 / v2）
 * 5) 删除动态
 * 6) 修改动态（v2）
 *
 * 说明：
 * - 该类与 MyBatis-Plus 搭配使用，Page/Wrapper 负责分页与条件查询
 * - UploadProperties + UrlGenerator 用于把 mediaPath 转成可访问 URL
 */
@Service
@Slf4j
public class BlogServiceImpl implements BlogService {

  private final BlogMapper blogMapper;
  private final CommentMapper commentMapper;
  private final UserMapper userMapper;
  private final MediaMapper mediaMapper;
  private final BlogMediaMapper blogMediaMapper;
  private final UploadProperties uploadProperties;
  private final LikeRecordMapper likeRecordMapper;
  private final BlogStatsMapper blogStatsMapper;
  private final UserStatsMapper userStatsMapper;

  /**
   * 构造注入：数据访问层 Mapper + 上传配置
   */
  public BlogServiceImpl(
    BlogMapper blogMapper,
    CommentMapper commentMapper,
    UserMapper userMapper,
    MediaMapper mediaMapper,
    BlogMediaMapper blogMediaMapper,
    UploadProperties uploadProperties,
    LikeRecordMapper likeRecordMapper,
    BlogStatsMapper blogStatsMapper,
    UserStatsMapper userStatsMapper
  ) {
    this.blogMapper = blogMapper;
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
    this.mediaMapper = mediaMapper;
    this.blogMediaMapper = blogMediaMapper;
    this.uploadProperties = uploadProperties;
    this.likeRecordMapper = likeRecordMapper;
    this.blogStatsMapper = blogStatsMapper;
    this.userStatsMapper = userStatsMapper;
  }

  /**
   * 批量查询博客对应的图片 URL 列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的图片 URL 列表
   *
   * 典型用途：v1 看板返回 images: [url1, url2, ...]
   * 处理思路：
   * 1) blogIds -> 查 blog_media 关联表（排序）
   * 2) 提取 mediaIds -> 批量查 media 表
   * 3) 生成资源 URL -> 按 blogId 聚合
   */
  private Map<Long, List<String>> queryImagesByBlogIds(Collection<Long> blogIds) {
    // 参数兜底：空集合直接返回空 map，避免 SQL in () 以及无意义查询
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    // 1) 查询动态-媒体关联表（按 sortOrder 保证展示顺序）
    LambdaQueryWrapper<BlogMediaEntity> bmQw = new LambdaQueryWrapper<>();
    bmQw.in(BlogMediaEntity::getBlogId, blogIds)
      .orderByAsc(BlogMediaEntity::getSortOrder);

    List<BlogMediaEntity> blogMediaList = blogMediaMapper.selectList(bmQw);
    if (blogMediaList == null || blogMediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    // 2) 关联表 -> mediaIds（去重）
    Set<Long> mediaIds = blogMediaList.stream()
      .map(BlogMediaEntity::getMediaId)
      .collect(Collectors.toSet());

    // 3) 批量查 media 表
    List<MediaEntity> mediaList = mediaMapper.selectBatchIds(mediaIds);
    if (mediaList == null || mediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    // 4) mediaId -> mediaEntity map，方便 O(1) 取对象
    Map<Long, MediaEntity> mediaMap = mediaList.stream()
      .collect(Collectors.toMap(MediaEntity::getMediaId, m -> m));

    // 5) 聚合：blogId -> List<String(url)>
    Map<Long, List<String>> result = new HashMap<>();
    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      // 生成可访问 URL（由配置决定 baseUrl/publicPrefix 等）
      String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
      if (url == null || url.isBlank()) continue;

      // 按 blogId 聚合，保留顺序（因为 blogMediaList 已按 sortOrder 排序）
      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>()).add(url);
    }
    return result;
  }

  /**
   * 批量查询博客对应的媒体列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的 mediaList（已生成完整 url/previewUrl，且只保留 image/video）
   *
   * 典型用途：v2 看板返回 mediaList: [{mediaType,url,previewUrl,width,height,duration}, ...]
   */
  private Map<Long, List<BlogBoardResponseV2DTO.MediaItem>> queryMediaListByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    // 1) 查关联表，排序确保前端展示顺序正确
    LambdaQueryWrapper<BlogMediaEntity> bmQw = new LambdaQueryWrapper<>();
    bmQw.in(BlogMediaEntity::getBlogId, blogIds)
      .orderByAsc(BlogMediaEntity::getSortOrder);

    List<BlogMediaEntity> blogMediaList = blogMediaMapper.selectList(bmQw);
    if (blogMediaList == null || blogMediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    // 2) 提取 mediaIds 批量查 media
    Set<Long> mediaIds = blogMediaList.stream()
      .map(BlogMediaEntity::getMediaId)
      .collect(Collectors.toSet());

    List<MediaEntity> mediaList = mediaMapper.selectBatchIds(mediaIds);
    if (mediaList == null || mediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    // 3) 构建 mediaMap 便于快速查询
    Map<Long, MediaEntity> mediaMap = mediaList.stream()
      .collect(Collectors.toMap(MediaEntity::getMediaId, m -> m));

    // 4) 聚合结果：blogId -> List<MediaItem>
    Map<Long, List<BlogBoardResponseV2DTO.MediaItem>> result = new HashMap<>();

    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      // 只允许 image / video（其它类型直接不返回）
      // 这里把 DB 的 MediaTypeEnum 映射成接口文档规定的字符串类型
      String mediaType = BlogConverter.toBoardV2MediaType(media.getMediaType());
      if (mediaType == null) continue;

      // url：媒体资源访问地址
      String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
      if (url == null || url.isBlank()) continue;

      // 组装返回结构
      BlogBoardResponseV2DTO.MediaItem item = new BlogBoardResponseV2DTO.MediaItem();
      item.setMediaType(mediaType);
      item.setUrl(url);

      // 可选字段：有就返回（对齐接口文档，便于前端渲染/占位/时长展示）
      item.setWidth(media.getWidth());
      item.setHeight(media.getHeight());
      item.setDuration(media.getDuration());

      // previewUrl：视频封面/预览图（如果存在）
      String previewUrl = UrlGenerator.makeResourseUrl(media.getPreviewPath(), uploadProperties);
      if (previewUrl != null && !previewUrl.isBlank()) {
        item.setPreviewUrl(previewUrl);
      }

      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>()).add(item);
    }

    return result;
  }

  /**
   * 批量查询博客对应的媒体列表（按 sortOrder 排序）
   * key = blogId, value = DetailV2 的 mediaList（只保留 image/video）
   *
   * 与看板 v2 的 mediaList 类似，但使用的是 DetailV2DTO 的 MediaItem 类型。
   * 封装在 BlogConverter.toDetailV2MediaItem 内部，避免重复拼装逻辑。
   */
  private Map<Long, List<BlogDetailResponseV2DTO.MediaItem>> queryDetailV2MediaListByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    LambdaQueryWrapper<BlogMediaEntity> bmQw = new LambdaQueryWrapper<>();
    bmQw.in(BlogMediaEntity::getBlogId, blogIds)
      .orderByAsc(BlogMediaEntity::getSortOrder);

    List<BlogMediaEntity> blogMediaList = blogMediaMapper.selectList(bmQw);
    if (blogMediaList == null || blogMediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    Set<Long> mediaIds = blogMediaList.stream()
      .map(BlogMediaEntity::getMediaId)
      .collect(Collectors.toSet());

    List<MediaEntity> mediaList = mediaMapper.selectBatchIds(mediaIds);
    if (mediaList == null || mediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<Long, MediaEntity> mediaMap = mediaList.stream()
      .collect(Collectors.toMap(MediaEntity::getMediaId, m -> m));

    Map<Long, List<BlogDetailResponseV2DTO.MediaItem>> result = new HashMap<>();
    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      // converter 内部会：
      // - 过滤非 image/video
      // - 生成 url/previewUrl
      // - 拷贝 width/height/duration 等字段
      BlogDetailResponseV2DTO.MediaItem item = BlogConverter.toDetailV2MediaItem(media, uploadProperties);
      if (item == null) continue;

      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>()).add(item);
    }

    return result;
  }

  /**
   * 批量查询博客对应的媒体列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的 mediaList（已生成完整 url/previewUrl，且只保留 image/video）
   */
  private Map<Long, List<MyBlogResponseV2DTO.MediaItem>> queryMyMediaListV2ByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    LambdaQueryWrapper<BlogMediaEntity> bmQw = new LambdaQueryWrapper<>();
    bmQw.in(BlogMediaEntity::getBlogId, blogIds)
      .orderByAsc(BlogMediaEntity::getSortOrder);

    List<BlogMediaEntity> blogMediaList = blogMediaMapper.selectList(bmQw);
    if (blogMediaList == null || blogMediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    Set<Long> mediaIds = blogMediaList.stream()
      .map(BlogMediaEntity::getMediaId)
      .collect(Collectors.toSet());

    List<MediaEntity> mediaList = mediaMapper.selectBatchIds(mediaIds);
    if (mediaList == null || mediaList.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<Long, MediaEntity> mediaMap = mediaList.stream()
      .collect(Collectors.toMap(MediaEntity::getMediaId, m -> m));

    Map<Long, List<MyBlogResponseV2DTO.MediaItem>> result = new HashMap<>();

    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      // 转为 DTO（内部会过滤非 image/video，生成 url/previewUrl）
      MyBlogResponseV2DTO.MediaItem item = BlogConverter.toMyBlogV2MediaItem(media, uploadProperties);
      if (item == null) continue;

      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>()).add(item);
    }

    return result;
  }

  /**
   * 一次性统计评论数：blogId -> count
   * 只统计：status=1(PUBLISHED) 且 is_deleted=0
   *
   * 使用 selectMaps + groupBy 来减少 N+1 查询。
   */
  private Map<Long, Integer> queryCommentCountByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    // 这里用 QueryWrapper 是因为要写 select 别名与 groupBy（更直观）
    QueryWrapper<CommentEntity> qw = new QueryWrapper<>();
    qw.in("blog_id", blogIds)
      .eq("status", BlogStatus.PUBLISHED.getCode())
      .eq("is_deleted", DeleteFlag.NOT_DELETED.getCode())
      .select("blog_id AS blogId", "COUNT(1) AS cnt")
      .groupBy("blog_id");

    List<Map<String, Object>> rows = commentMapper.selectMaps(qw);
    if (rows == null || rows.isEmpty()) {
      return Collections.emptyMap();
    }

    // 将 selectMaps 的结果安全地解析为 blogId -> cnt
    Map<Long, Integer> map = new HashMap<>();
    for (Map<String, Object> row : rows) {
      // 兼容不同驱动/MP版本可能返回的 key
      Object blogIdObj = row.get("blogId");
      if (blogIdObj == null) blogIdObj = row.get("blog_id");

      Object cntObj = row.get("cnt");
      if (blogIdObj == null) continue;

      long bid = ((Number) blogIdObj).longValue();
      int cnt = (cntObj == null) ? 0 : ((Number) cntObj).intValue();
      map.put(bid, cnt);
    }
    return map;
  }

  /**
   * 一次性统计点赞数：blogId -> count
   */
  private Map<Long, Integer> queryLikeCountByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

    List<BlogStatsEntity> statsList = blogStatsMapper.selectBatchIds(blogIds);
    if (statsList == null || statsList.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<Long, Integer> map = new HashMap<>();
    for (BlogStatsEntity stats : statsList) {
      map.put(stats.getBlogId(), stats.getLikeCount());
    }
    return map;
  }

  /**
   * 批量查询当前用户是否已点赞：blogId -> isLiked
   */
  private Map<Long, Boolean> queryLikedStatusByBlogIds(Collection<Long> blogIds, Long currUserId) {
    if (blogIds == null || blogIds.isEmpty() || currUserId == null) {
      return Collections.emptyMap();
    }

    LambdaQueryWrapper<LikeRecordEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.in(LikeRecordEntity::getBlogId, blogIds)
      .eq(LikeRecordEntity::getUserId, currUserId)
      .eq(LikeRecordEntity::getStatus, 1);

    List<LikeRecordEntity> likedList = likeRecordMapper.selectList(wrapper);
    if (likedList == null || likedList.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<Long, Boolean> map = new HashMap<>();
    for (LikeRecordEntity record : likedList) {
      map.put(record.getBlogId(), true);
    }
    return map;
  }

  // ===== 1. 公共动态看板 /api/blogs =====

  /**
   * v1 看板：返回 images（纯图片 URL 列表）
   * - 只查已发布 + 未删除
   * - 支持按时间倒序
   */
  @Override
  public BlogBoardResponseDTO getBlogBoard(int page, int size, String sort, Long currUserId) {

    // MP 分页对象
    Page<BlogEntity> mpPage = new Page<>(page, size);

    // 条件构造器（Lambda 方式避免写字符串字段）
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    // 只返回已发布且未删除
    wrapper.eq(BlogEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    // 排序（当前仅支持 time）
    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    // 分页查询 blog
    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    // 空页：统一用 converter 构造空响应结构
    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildBoardResponseDTO(page, size, 0L, Collections.emptyList());
    }

    // 1) 批量取 blogIds，后续关联查询使用
    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();

    // 2) 批量查图片 URL（v1 使用 images）
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);

    // 3) 批量查作者信息（避免 N+1）
    Set<Long> userIds = blogs.stream().map(BlogEntity::getUserId).collect(Collectors.toSet());
    List<UserEntity> userList = userMapper.selectBatchIds(userIds);

    // userId -> authorDTO
    Map<Long, AuthorInfoDTO> authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
      .stream()
      .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));

    // 4) 批量统计评论数
    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

    // 5) 批量查点赞数
    Map<Long, Integer> likeCountMap = queryLikeCountByBlogIds(blogIds);

    // 6) 批量查当前用户是否已点赞
    Map<Long, Boolean> likedMap = queryLikedStatusByBlogIds(blogIds, currUserId);

    // 5) 拼装 items（每条动态 + 作者 + 评论数 + 点赞数 + 是否点赞 + images）
    List<BlogBoardResponseDTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toBoardItemDTO(
        blog,
        authorMap.get(blog.getUserId()),
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        likeCountMap.getOrDefault(blog.getBlogId(), 0),
        likedMap.getOrDefault(blog.getBlogId(), false),
        imagesMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    // 6) 返回分页结构
    return BlogConverter.buildBoardResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }

  // ===== 1. 公共动态看板V2 /api/v2/blogs =====

  /**
   * v2 看板：返回 mediaList（图片/视频统一模型）
   * - 只查已发布 + 未删除
   * - 当前只实现 time 排序
   */
  @Override
  public BlogBoardResponseV2DTO getBlogBoardV2(int page, int size, String sort, Long currUserId) {

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    wrapper.eq(BlogEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    // 本迭代仅实现 time
    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    // 空页直接返回（用 converter 统一构建）
    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildBoardResponseV2DTO(page, size, 0L, Collections.emptyList());
    }

    // blogIds
    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();

    // mediaListMap（V2）
    Map<Long, List<BlogBoardResponseV2DTO.MediaItem>> mediaListMap = queryMediaListByBlogIds(blogIds);

    // authorMap
    Set<Long> userIds = blogs.stream().map(BlogEntity::getUserId).collect(Collectors.toSet());
    List<UserEntity> userList = userMapper.selectBatchIds(userIds);

    Map<Long, AuthorInfoDTO> authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
      .stream()
      .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));

    // commentCountMap
    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

    // likeCountMap
    Map<Long, Integer> likeCountMap = queryLikeCountByBlogIds(blogIds);

    // likedMap
    Map<Long, Boolean> likedMap = queryLikedStatusByBlogIds(blogIds, currUserId);

    // items：交给 converter 拼装
    List<BlogBoardResponseV2DTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toBoardItemV2DTO(
        blog,
        authorMap.get(blog.getUserId()),
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        likeCountMap.getOrDefault(blog.getBlogId(), 0),
        likedMap.getOrDefault(blog.getBlogId(), false),
        mediaListMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    // ====== 内容截断 + 省略号 ======
    final int maxLen = 50; // 最大字数
    for (BlogBoardResponseV2DTO.BlogItem item : items) {
      if (item == null) continue;

      String content = item.getContent();
      if (content == null) continue;

      if (content.length() > maxLen) {
        item.setContent(content.substring(0, maxLen) + "...");
      }
    }

    return BlogConverter.buildBoardResponseV2DTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }

  // ===== 2. 我的动态 /api/my/blogs =====

  /**
   * 我的动态列表：
   * - userId 由拦截器注入（controller 用 @RequestAttribute 获取）
   * - 只查未删除
   */
  @Override
  public MyBlogResponseDTO getMyBlogs(Long userId, int page, int size, String sort) {

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    // 只查自己 + 未删除
    wrapper.eq(BlogEntity::getUserId, userId)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    // 排序：按发布时间倒序
    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildMyBlogResponseDTO(page, size, 0L, Collections.emptyList());
    }

    // 批量数据准备：图片 + 评论数
    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);
    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

    // 拼装 items
    List<MyBlogResponseDTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toMyBlogItemDTO(
        blog,
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        imagesMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    return BlogConverter.buildMyBlogResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }

  // ===== 2. 我的动态V2 /api/v2/my/blogs =====
  @Override
  public MyBlogResponseV2DTO getMyBlogsV2(Long userId, int page, int size, String sort) {

    log.info("getMyBlogsV2 start, userId={}, page={}, size={}, sort={}", userId, page, size, sort);

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    // 对齐接口说明：已发布且未删除
    wrapper.eq(BlogEntity::getUserId, userId)
      .eq(BlogEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    log.info("getMyBlogsV2 queried, userId={}, total={}, records={}",
      userId, resultPage.getTotal(), (blogs == null ? 0 : blogs.size()));

    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildMyBlogResponseV2DTO(page, size, 0L, Collections.emptyList());
    }

    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();

    // 批量 mediaList（V2）
    log.debug("getMyBlogsV2 batch query mediaList, blogIds.size={}", blogIds.size());
    Map<Long, List<MyBlogResponseV2DTO.MediaItem>> mediaListMap = queryMyMediaListV2ByBlogIds(blogIds);

    // 批量 commentCount
    log.debug("getMyBlogsV2 batch query commentCount, blogIds.size={}", blogIds.size());
    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

    // 批量 likeCount
    log.debug("getMyBlogsV2 batch query likeCount, blogIds.size={}", blogIds.size());
    Map<Long, Integer> likeCountMap = queryLikeCountByBlogIds(blogIds);

    // items：放进 converter 做转换
    List<MyBlogResponseV2DTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toMyBlogItemV2DTO(
        blog,
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        likeCountMap.getOrDefault(blog.getBlogId(), 0),
        mediaListMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    log.info("getMyBlogsV2 done, userId={}, items={}", userId, items.size());

    // 内容截断 + 省略号
    final int maxLen = 50; // 最大字数
    for (MyBlogResponseV2DTO.BlogItem item : items) {
      if (item == null) continue;

      String content = item.getContent(); // 如果字段名不同，改这里
      if (content == null) continue;

      if (content.length() > maxLen) {
        item.setContent(content.substring(0, maxLen) + "...");
      }
    }

    return BlogConverter.buildMyBlogResponseV2DTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }


  // ===== 3. 动态详情 /api/blogs/{blogId} =====

  /**
   * v1 动态详情：
   * - 查询 blog + 作者 + 评论数 + 点赞数 + 是否点赞 + images
   * - 若动态不存在或已删除，返回 null（由 controller 返回错误信息）
   */
  @Override
  public BlogDetailResponseDTO getBlogDetail(Long blogId, Long currUserId) {
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      return null;
    }

    // 作者信息
    UserEntity user = userMapper.selectById(blog.getUserId());
    AuthorInfoDTO author = (user == null) ? null : BlogConverter.toAuthorInfoDTO(user);

    // 评论统计：只统计已发布且未删除的评论
    LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
    cqw.eq(CommentEntity::getBlogId, blogId)
      .eq(CommentEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());
    long commentCount = commentMapper.selectCount(cqw);

    // 点赞数
    int likeCount = 0;
    BlogStatsEntity stats = blogStatsMapper.selectById(blogId);
    if (stats != null) {
      likeCount = stats.getLikeCount();
    }

    // 是否点赞
    boolean isLiked = false;
    if (currUserId != null) {
      LambdaQueryWrapper<LikeRecordEntity> lqw = new LambdaQueryWrapper<>();
      lqw.eq(LikeRecordEntity::getBlogId, blogId)
        .eq(LikeRecordEntity::getUserId, currUserId)
        .eq(LikeRecordEntity::getStatus, 1);
      isLiked = likeRecordMapper.selectCount(lqw) > 0;
    }

    // 图片列表（v1）
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(List.of(blogId));
    List<String> images = imagesMap.getOrDefault(blogId, Collections.emptyList());

    return BlogConverter.toDetailDTO(blog, author, (int) commentCount, likeCount, isLiked, images);
  }

  // ===== 3. 动态详情V2 /api/v2/blogs/{blogId} =====

  /**
   * v2 动态详情：
   * - 返回 mediaList（图/视频统一）
   * - 支持 canEdit（依赖 currUserId 与 blog.userId 是否一致）
   */
  @Override
  public BlogDetailResponseV2DTO getBlogDetailV2(Long blogId, Long currUserId) {

    // [入口日志] 记录请求关键参数（blogId + currUserId）
    log.info("[getBlogDetailV2] start, blogId={}, currUserId={}", blogId, currUserId);

    // 1) 查动态本体
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      return null;
    }

    // 2) 查作者信息（用于返回 author）
    UserEntity user = userMapper.selectById(blog.getUserId());
    AuthorInfoDTO author = (user == null) ? null : BlogConverter.toAuthorInfoDTO(user);

    // 3) 统计评论数（只统计 PUBLISHED + 未删除）
    LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
    cqw.eq(CommentEntity::getBlogId, blogId)
      .eq(CommentEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());
    long commentCount = commentMapper.selectCount(cqw);

    // 4) 查询详情 mediaList（只保留 image/video）
    Map<Long, List<BlogDetailResponseV2DTO.MediaItem>> mediaMap = queryDetailV2MediaListByBlogIds(List.of(blogId));
    List<BlogDetailResponseV2DTO.MediaItem> mediaList = mediaMap.getOrDefault(blogId, Collections.emptyList());

    // 5) canEdit：是否可编辑（通常判断作者==当前登录用户）
    boolean canEdit = BlogConverter.calcCanEdit(blog, currUserId);
    log.info("[getBlogDetailV2] canEdit={}, currUserId={}, blogUserId={}", canEdit, currUserId, blog.getUserId());

    // 6) 统一由 converter 输出 DTO（减少 service 层 DTO 拼装复杂度）
    return BlogConverter.toDetailV2DTO(blog, author, (int) commentCount, mediaList, canEdit);
  }

  // ====== 发布动态：用远程分支（imageIdList） ======

  /**
   * v1 发布动态（imageIdList）：
   * - 从 request attribute 取 currUserId（强依赖登录）
   * - 插入 blog
   * - 校验/关联图片（最多 9 张，且必须是本人上传）
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogPostRespDTO postBlog(HttpServletRequest request, BlogPostRequestDTO dto) {

    // 当前登录用户（由拦截器注入）
    Long currUserId = (Long) request.getAttribute("currUserId");
    if (currUserId == null || currUserId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "用户未登录");
    }

    // 1) 插入 blog 主表
    BlogEntity blog = new BlogEntity();
    blog.setUserId(currUserId);
    blog.setContent(dto.getContent());
    blog.setPublishTime(LocalDateTime.now());
    blog.setStatus(BlogStatus.PUBLISHED);
    blog.setIsDeleted(0);

    int blogInsertCount = blogMapper.insert(blog);
    if (blogInsertCount != 1) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态发布失败，请重试");
    }

    // 2) 关联图片（imageIdList）
    if (dto.getImageIdList() != null && dto.getImageIdList().length > 0) {

      // 约束：最多 9 张
      if (dto.getImageIdList().length > 9) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "单次发布博客最多可关联9张图片");
      }

      // sortOrder：前端展示顺序
      int sortOrder = 1;
      for (Long imageId : dto.getImageIdList()) {
        if (imageId == null || imageId <= 0) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片ID不合法：" + imageId);
        }

        // 校验媒体存在
        MediaEntity media = mediaMapper.selectById(imageId);
        if (media == null) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片不存在");
        }

        // 校验媒体归属：只能关联自己上传的资源
        if (media.getUploaderId() == null || !Objects.equals(media.getUploaderId(), blog.getUserId())) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "存在非本人的图片ID，发布失败");
        }

        // 插入关联表
        BlogMediaEntity blogMedia = new BlogMediaEntity();
        blogMedia.setBlogId(blog.getBlogId());
        blogMedia.setMediaId(imageId);
        blogMedia.setSortOrder(sortOrder);

        try {
          blogMediaMapper.insert(blogMedia);
        } catch (Exception e) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片关联失败，发布失败");
        }

        sortOrder++;
      }
    }

    // 3) 构建返回
    BlogPostRespDTO resp = new BlogPostRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(blog.getStatus());
    resp.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    return resp;
  }

  /**
   * 发布动态V2
   * /api/v2/blogs 服务
   *
   * v2 使用 mediaList（可包含图片/视频）
   * - 强依赖登录（userId 必须合法）
   * - 插入 blog
   * - 关联媒体（最多 9 个，且必须是本人上传）
   * - 根据媒体类型推导 blogType（text/image/video）
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogPostResponeseV2DTO postBlogV2(Long userId, BlogPostRequestV2DTO dto) {
    if (userId == null || userId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "用户未登录");
    }

    log.info("开始插入动态数据");

    // 1) 插入 blog 主表
    BlogEntity blog = new BlogEntity();
    // 无需设置is_deleted与is_edited字段：依赖数据库默认值
    // status字段这里明确设置，防止数据库默认值变化带来歧义
    blog.setUserId(userId);
    blog.setContent(dto.getContent());
    blog.setPublishTime(LocalDateTime.now());
    blog.setStatus(BlogStatus.PUBLISHED);

    int inserCnt = blogMapper.insert(blog);
    if(inserCnt != 1) {
      log.error("动态数据插入失败");
      throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "动态发布失败，请重试");
    }

    // 2) 读取请求媒体列表
    List<MediaObject> mediaList = dto.getMediaList();

    // 3) 关联动态与媒体
    log.info("开始关联动态与媒体...");
    if(mediaList.size() > 9) {
      log.error("媒体数量与预期不一致");
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "单次发布博客最多可关联9个媒体");
    }

    // 默认类型为 text，根据媒体内容升级为 image / video
    String type = "text";

    for(int i = 0; i < mediaList.size(); i++) {
      MediaObject media =  mediaList.get(i);

      // mediaId 合法性校验
      if(media.getMediaId() <= 0) {
        log.error("非法媒体ID: {}", media.getMediaId());
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "媒体ID不合法：" + media.getMediaId());
      }

      // 校验媒体存在性
      MediaEntity mediaEntity = mediaMapper.selectById(media.getMediaId());
      if(mediaEntity == null) {
        log.error("不存在此媒体: {}", media.getMediaId());
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "媒体不存在:" + media.getMediaId() );
      }

      // 校验归属：只能关联本人上传资源
      if (mediaEntity.getUploaderId() == null || !Objects.equals(mediaEntity.getUploaderId(), blog.getUserId())) {
        log.error("存在非本人媒体{}, 发布失败", media.getMediaId());
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "存在非本人的图片ID，发布失败");
      }

      // 推导博客类型: 有视频则 video 优先；否则有图片则 image；否则 text
      if(!"video".equals(type) && mediaEntity.getMediaType() == MediaTypeEnum.VIDEO) {
        type = "video";
      } else if(!"image".equals(type) && !"video".equals(type) && mediaEntity.getMediaType() == MediaTypeEnum.IMAGE) {
        type = "image";
      }

      // 插入关联表（sortOrder 从 1 开始）
      BlogMediaEntity blogMedia = new BlogMediaEntity();
      blogMedia.setBlogId(blog.getBlogId());
      blogMedia.setMediaId(media.getMediaId());
      blogMedia.setSortOrder(i + 1);

      try {
        blogMediaMapper.insert(blogMedia);
      } catch (Exception e) {
        log.error("关联媒体{}错误, 动态发布失败", media.getMediaId());
        throw new BusinessException(ErrorCode.SERVER_ERROR, "动态发布失败");
      }
    }

    // 4) 构建返回
    BlogPostResponeseV2DTO resp = new BlogPostResponeseV2DTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(blog.getStatus());
    resp.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    resp.setBlogType(type);
    return resp;
  }

  /**
   * 删除动态：
   * - 校验动态存在且未删除
   * - 校验操作者是作者本人
   * - 更新 blog：is_deleted=1 + status=DELETED
   * - 同步更新评论：is_deleted=1 + status=0（下架）
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogDeleteRespDTO deleteBlog(Long userId, Long blogId) {

    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      throw new BusinessException(1001, "动态不存在或已删除");
    }

    if (!Objects.equals(blog.getUserId(), userId)) {
      throw new BusinessException(1001, "用户没有删除该动态的权限");
    }

    // 1) 删除动态（逻辑删除 + 状态下架）
    LambdaUpdateWrapper<BlogEntity> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(BlogEntity::getBlogId, blogId)
      .set(BlogEntity::getIsDeleted, 1)
      .set(BlogEntity::getStatus, BlogStatus.DELETED)
      .set(BlogEntity::getUpdateTime, LocalDateTime.now());
    blogMapper.update(null, updateWrapper);

    // 2) 同步删除评论（逻辑删除 + 下架）
    LambdaUpdateWrapper<CommentEntity> commentWrapper = new LambdaUpdateWrapper<>();
    commentWrapper.eq(CommentEntity::getBlogId, blogId)
      .set(CommentEntity::getIsDeleted, 1)
      .set(CommentEntity::getStatus, 0)
      .set(CommentEntity::getUpdateTime, LocalDateTime.now());
    commentMapper.update(null, commentWrapper);

    // 3) 返回结果
    BlogDeleteRespDTO resp = new BlogDeleteRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(BlogStatus.DELETED);
    return resp;
  }

  /**
   * 修改动态（v2）：
   * - 必须本人
   * - 必须在 24 小时内
   * - 只支持修改文本 content（当前版本）
   * - 更新 is_edited + update_time
   */
  @Override
  @Transactional // 目前操作简单, 这里加事务是为了方便以后扩展
  public BlogUpdateResponeseDTO updatePost(Long userId, Long blogId, BlogUpdateRequestDTO dto) {
    // 参数校验：userId/blogId/content 基本合法性
    if (userId == null || userId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "userId 不合法");
    }
    if (blogId == null || blogId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "blogId 不合法");
    }
    if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "content 不能为空");
    }

    // 1) 查询动态
    log.info("开始查询动态{}...", blogId);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();
    // 说明：这里用 blogId 条件；MP 配置若含逻辑删除，会自动过滤已删除数据
    wrapper.eq(BlogEntity::getBlogId, blogId);

    BlogEntity blog = blogMapper.selectOne(wrapper);

    if(blog == null) {
      log.error("动态查询失败, 动态{}不存在", blogId);
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在");
    }

    // 2) 权限校验：必须是作者本人
    if(!Objects.equals(blog.getUserId(), userId)) {
      log.error("用户{}不是动态{}的作者, 因此无法编辑此动态", userId, blogId);
      throw new BusinessException(ErrorCode.UNAUTHORIZED, "无权限编辑此动态");
    }

    // 3) 编辑时限校验：以发布时间 publishTime 为基准；若为空则退回 createTime
    LocalDateTime baseTime = blog.getPublishTime() != null ? blog.getPublishTime() : blog.getCreateTime();
    if (baseTime == null) {
      log.error("数据库异常, 动态{}缺少发布时间/创建时间", blogId);
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }

    LocalDateTime now = LocalDateTime.now();

    // 超过 24h 不允许编辑
    if (baseTime.plusHours(24).isBefore(now)) {
      log.warn("无法编辑动态{}, 因为已超过24h编辑时间范围", blogId);
      throw new BusinessException(ErrorCode.BLOG_EDIT_EXPIRED);
    }

    // 4) 组装更新内容
    String newContent = dto.getContent().trim();

    // 5) 更新数据库（同时带条件 blog_id + user_id 防止越权更新）
    UpdateWrapper<BlogEntity> updateWrapper = new UpdateWrapper<>();
    updateWrapper.eq("blog_id", blogId)
      .eq("user_id", userId)
      .set("content", newContent)
      .set("is_edited", 1)
      .set("update_time", now);

    int row = blogMapper.update(null, updateWrapper);
    if (row != 1) {
      log.error("修改动态{}失败, 数据库异常, affectedRows={}", blogId, row);
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }

    log.info("更新动态 {} 完毕", blogId);

    // 6) 返回更新结果
    BlogUpdateResponeseDTO updateResult = new BlogUpdateResponeseDTO();
    updateResult.setBlogId(blogId);
    updateResult.setContent(newContent);
    updateResult.setUpdatedTime(DateFormatUtils.formatLocalDateTime(now));
    updateResult.setIsEdited(true);
    return updateResult;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogLikeOperateResponseDTO likeOperate(Long userId, Long blogId) {
    log.info("[likeOperate] start, userId={}, blogId={}", userId, blogId);

    // 1) 校验用户和博客是否存在
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已被删除");
    }

    UserEntity user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "用户不存在");
    }

    // 2) 查询是否已点赞
    LambdaQueryWrapper<LikeRecordEntity> likeWrapper = new LambdaQueryWrapper<>();
    likeWrapper.eq(LikeRecordEntity::getBlogId, blogId)
      .eq(LikeRecordEntity::getUserId, userId);
    LikeRecordEntity existingLike = likeRecordMapper.selectOne(likeWrapper);

    // 3) 获取或创建 blog_stats
    BlogStatsEntity blogStats = blogStatsMapper.selectById(blogId);
    if (blogStats == null) {
      blogStats = new BlogStatsEntity();
      blogStats.setBlogId(blogId);
      blogStats.setCommentCount(0);
      blogStats.setLikeCount(0);
      blogStatsMapper.insert(blogStats);
    }

    // 4) 获取或创建 user_stats（作者的）
    Long authorId = blog.getUserId();
    UserStatsEntity authorStats = userStatsMapper.selectById(authorId);
    if (authorStats == null) {
      authorStats = new UserStatsEntity();
      authorStats.setUserId(authorId);
      authorStats.setBlogCount(0);
      authorStats.setLikeReceivedCount(0);
      authorStats.setFollowingCount(0);
      authorStats.setFansCount(0);
      userStatsMapper.insert(authorStats);
    }

    if (existingLike == null) {
      // 点赞操作
      LikeRecordEntity newLike = new LikeRecordEntity();
      newLike.setBlogId(blogId);
      newLike.setUserId(userId);
      newLike.setCreateTime(LocalDateTime.now());
      likeRecordMapper.insert(newLike);

      // 更新 blog_stats.likeCount
      LambdaUpdateWrapper<BlogStatsEntity> blogStatsUpdate = new LambdaUpdateWrapper<>();
      blogStatsUpdate.eq(BlogStatsEntity::getBlogId, blogId)
        .setSql("like_count = like_count + 1");
      blogStatsMapper.update(null, blogStatsUpdate);
      blogStats.setLikeCount(blogStats.getLikeCount() + 1);

      // 更新 user_stats.likeReceivedCount（只有不是自己点赞自己才增加）
      if (!Objects.equals(userId, authorId)) {
        LambdaUpdateWrapper<UserStatsEntity> userStatsUpdate = new LambdaUpdateWrapper<>();
        userStatsUpdate.eq(UserStatsEntity::getUserId, authorId)
          .setSql("like_received_count = like_received_count + 1");
        userStatsMapper.update(null, userStatsUpdate);
      }

      log.info("[likeOperate] liked, userId={}, blogId={}", userId, blogId);
    } else {
      // 取消点赞操作
      likeRecordMapper.delete(likeWrapper);

      // 更新 blog_stats.likeCount
      LambdaUpdateWrapper<BlogStatsEntity> blogStatsUpdate = new LambdaUpdateWrapper<>();
      blogStatsUpdate.eq(BlogStatsEntity::getBlogId, blogId)
        .gt(BlogStatsEntity::getLikeCount, 0)
        .setSql("like_count = like_count - 1");
      blogStatsMapper.update(null, blogStatsUpdate);
      blogStats.setLikeCount(Math.max(0, blogStats.getLikeCount() - 1));

      // 更新 user_stats.likeReceivedCount（只有不是自己点赞自己才减少）
      if (!Objects.equals(userId, authorId)) {
        LambdaUpdateWrapper<UserStatsEntity> userStatsUpdate = new LambdaUpdateWrapper<>();
        userStatsUpdate.eq(UserStatsEntity::getUserId, authorId)
          .gt(UserStatsEntity::getLikeReceivedCount, 0)
          .setSql("like_received_count = like_received_count - 1");
        userStatsMapper.update(null, userStatsUpdate);
      }

      log.info("[likeOperate] unliked, userId={}, blogId={}", userId, blogId);
    }

    // 5) 返回当前点赞数
    BlogLikeOperateResponseDTO response = new BlogLikeOperateResponseDTO();
    response.setCurrentLikeCount(blogStats.getLikeCount());
    return response;
  }

  public BlogSearchResponseDTO searchBlog(BlogSearchRequestDTO dto) {

    int page = dto.getPage();
    int size = dto.getSize();
    String keyword = dto.getKeyword();

    // 分页参数校验
    if (page < 1) {
      log.warn("分页参数page={}不合法，已修正为1", page);
      page = 1;
    }
    if (size < 1 || size > 100) {
      log.warn("分页参数size={}不合法（范围1-100），已修正为10", size);
      size = 10;
    }

    // 构建分页对象
    Page<BlogEntity> mpPage = new Page<>(page, size);
    log.info("分页对象构建完成，当前页：{}，每页条数：{}", mpPage.getCurrent(), mpPage.getSize());

    // 构建查询条件
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    wrapper.like(BlogEntity::getContent, keyword)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode())
      .eq(BlogEntity::getStatus, BlogStatus.PUBLISHED.getCode());

    // 排序
    if ("time".equals(dto.getSort())) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    // 执行分页查询
    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    if (blogs.isEmpty()) {
      log.info("当前查询条件下无数据");
      return buildEmptyResponse(page, size);
    }

    // 获取关联数据
    // 获取用户信息
    Set<Long> userIds = blogs.stream().map(BlogEntity::getUserId).collect(Collectors.toSet());
    log.info("开始查询关联用户信息，userId列表：{}", userIds);
    List<UserEntity> users = userMapper.selectBatchIds(userIds);
    Map<Long, UserEntity> userMap = users.stream()
      .collect(Collectors.toMap(UserEntity::getUserId, u -> u));
    log.info("关联用户信息查询完成，共查询到{}个用户", users.size());

    // 转换为响应DTO
    List<BlogSearchResponseDTO.BlogItem> blogItems = blogs.stream().map(blog -> {
      BlogSearchResponseDTO.BlogItem item = new BlogSearchResponseDTO.BlogItem();
      item.setBlogId(blog.getBlogId());

      // 设置发布者信息
      UserEntity user = userMap.get(blog.getUserId());
      if (user != null) {
        BlogSearchResponseDTO.PublisherInfoDTO author = new BlogSearchResponseDTO.PublisherInfoDTO();
        author.setUserId(user.getUserId());
        author.setNickname(user.getNickname());
        author.setAccount(user.getAccount());
        item.setAuthor(author);
      } else {
        log.warn("动态ID={}的发布者ID={}未查询到用户信息", blog.getBlogId(), blog.getUserId());
      }

      // 获取博客ID集合，用于批量查询博客统计信息
      Set<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).collect(Collectors.toSet());
      log.info("开始查询关联博客统计信息，blogId列表：{}", blogIds);

      List<BlogStatsEntity> statsList = blogStatsMapper.selectBatchIds(blogIds);
      Map<Long, BlogStatsEntity> statsMap = statsList.stream()
        .collect(Collectors.toMap(BlogStatsEntity::getBlogId, s -> s));
      log.info("关联博客统计信息查询完成，共查询到{}条统计数据", statsList.size());

      BlogStatsEntity stats = statsMap.get(blog.getBlogId());
      if (stats != null) {
        item.setLikeCount(stats.getLikeCount());    // 点赞数
        item.setCommentCount(stats.getCommentCount());// 评论数
      }


      // 设置内容摘要（截取50字）
      String content = blog.getContent();
      if (content != null) {
        item.setContent(content.length() > 50 ? content.substring(0, 50) : content);
      }

      // 查询媒体资源关联关系
      QueryWrapper<BlogMediaEntity> blogMediaQuery = new QueryWrapper<>();
      blogMediaQuery.eq("blog_id", blog.getBlogId())
        .orderByAsc("sort_order");
      List<BlogMediaEntity> blogMediaEntities = blogMediaMapper.selectList(blogMediaQuery);

      List<BlogSearchResponseDTO.MediaInfoDTO> mediaList = new ArrayList<>();
      if (!blogMediaEntities.isEmpty()) {
        // 提取媒体ID集合
        Set<Long> mediaIds = blogMediaEntities.stream()
          .map(BlogMediaEntity::getMediaId)
          .collect(Collectors.toSet());
        List<MediaEntity> mediaEntities = mediaMapper.selectBatchIds(mediaIds);
        Map<Long, MediaEntity> mediaMap = mediaEntities.stream()
          .collect(Collectors.toMap(MediaEntity::getMediaId, media -> media));

        // 组装媒体列表
        for (BlogMediaEntity blogMedia : blogMediaEntities) {
          MediaEntity media = mediaMap.get(blogMedia.getMediaId());
          if (media == null) {
            log.warn("媒体资源不存在，mediaId={}", blogMedia.getMediaId());
            continue;
          }

          BlogSearchResponseDTO.MediaInfoDTO mediaInfo = new BlogSearchResponseDTO.MediaInfoDTO();
          mediaInfo.setMediaType(BlogConverter.toBoardV2MediaType(media.getMediaType()));
          mediaInfo.setUrl(UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties));
          mediaInfo.setPreviewUrl(UrlGenerator.makeResourseUrl(media.getPreviewPath(), uploadProperties));
          mediaInfo.setWidth(media.getWidth() != null ? media.getWidth() : 0);
          mediaInfo.setHeight(media.getHeight() != null ? media.getHeight() : 0);
          mediaInfo.setDuration(media.getDuration() != null ? media.getDuration() : 0);

          mediaList.add(mediaInfo);
        }
      }

      item.setMediaList(mediaList);

      // 设置其他字段
      item.setPublishTime(DateFormatUtils.formatLocalDate(blog.getPublishTime()));

      return item;
    }).collect(Collectors.toList());

    // 6. 构建并返回分页结果
    BlogSearchResponseDTO responseDTO = new BlogSearchResponseDTO();
    responseDTO.setBlogList(blogItems);
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal(resultPage.getTotal());

    log.info("分页数据查询完成，最终返回：总条数={}，当前页数据条数={}",
      responseDTO.getTotal(), responseDTO.getBlogList().size());

    return responseDTO;
  }

  // 构建空响应
  private BlogSearchResponseDTO buildEmptyResponse(int page, int size) {
    BlogSearchResponseDTO responseDTO = new BlogSearchResponseDTO();
    responseDTO.setBlogList(List.of());
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal(0L);
    return responseDTO;
  }

  @Override
  public BlogLikeListResponseDTO getLikeList(Long blogId, int page, int size) {
    log.info("[getLikeList] start, blogId={}, page={}, size={}", blogId, page, size);

    // 1) 校验动态是否存在
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在或已被删除");
    }

    // 2) 分页参数校验
    if (page < 1) {
      log.warn("分页参数page={}不合法，已修正为1", page);
      page = 1;
    }
    if (size < 1 || size > 100) {
      log.warn("分页参数size={}不合法（范围1-100），已修正为10", size);
      size = 10;
    }

    // 3) 查询点赞记录总数
    LambdaQueryWrapper<LikeRecordEntity> countWrapper = new LambdaQueryWrapper<>();
    countWrapper.eq(LikeRecordEntity::getBlogId, blogId);
    long total = likeRecordMapper.selectCount(countWrapper);

    if (total == 0) {
      log.info("[getLikeList] no likes found, blogId={}", blogId);
      BlogLikeListResponseDTO response = new BlogLikeListResponseDTO();
      response.setUserList(List.of());
      response.setTotal(0L);
      return response;
    }

    // 4) 分页查询点赞记录
    Page<LikeRecordEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<LikeRecordEntity> likeWrapper = new LambdaQueryWrapper<>();
    likeWrapper.eq(LikeRecordEntity::getBlogId, blogId)
      .orderByDesc(LikeRecordEntity::getCreateTime);
    Page<LikeRecordEntity> resultPage = likeRecordMapper.selectPage(mpPage, likeWrapper);
    List<LikeRecordEntity> likeRecords = resultPage.getRecords();

    // 5) 获取点赞用户信息
    Set<Long> userIds = likeRecords.stream()
      .map(LikeRecordEntity::getUserId)
      .collect(Collectors.toSet());
    List<UserEntity> users = userMapper.selectBatchIds(userIds);
    Map<Long, UserEntity> userMap = users.stream()
      .collect(Collectors.toMap(UserEntity::getUserId, u -> u));

    // 6) 转换为响应DTO
    List<BlogLikeListResponseDTO.UserInfoDTO> userList = likeRecords.stream()
      .map(likeRecord -> {
        BlogLikeListResponseDTO.UserInfoDTO userInfo = new BlogLikeListResponseDTO.UserInfoDTO();
        UserEntity user = userMap.get(likeRecord.getUserId());
        if (user != null) {
          userInfo.setUserId(user.getUserId());
          userInfo.setNickname(user.getNickname());
          userInfo.setAvatar(user.getAvatar());
        }
        return userInfo;
      })
      .collect(Collectors.toList());

    log.info("[getLikeList] completed, blogId={}, total={}", blogId, total);

    BlogLikeListResponseDTO response = new BlogLikeListResponseDTO();
    response.setUserList(userList);
    response.setTotal(total);
    return response;
  }
}
