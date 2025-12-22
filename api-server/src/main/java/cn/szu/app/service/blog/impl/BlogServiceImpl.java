package cn.szu.app.service.blog.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.enums.MediaTypeEnum;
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

@Service
@Slf4j
public class BlogServiceImpl implements BlogService {

  private final BlogMapper blogMapper;
  private final CommentMapper commentMapper;
  private final UserMapper userMapper;
  private final MediaMapper mediaMapper;
  private final BlogMediaMapper blogMediaMapper;
  private final UploadProperties uploadProperties;

  public BlogServiceImpl(
    BlogMapper blogMapper,
    CommentMapper commentMapper,
    UserMapper userMapper,
    MediaMapper mediaMapper,
    BlogMediaMapper blogMediaMapper,
    UploadProperties uploadProperties
  ) {
    this.blogMapper = blogMapper;
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
    this.mediaMapper = mediaMapper;
    this.blogMediaMapper = blogMediaMapper;
    this.uploadProperties = uploadProperties;
  }

  /**
   * 批量查询博客对应的图片 URL 列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的图片 URL 列表
   */
  private Map<Long, List<String>> queryImagesByBlogIds(Collection<Long> blogIds) {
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

    Map<Long, List<String>> result = new HashMap<>();
    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
      if (url == null || url.isBlank()) continue;

      result.computeIfAbsent(bm.getBlogId(), id -> new ArrayList<>()).add(url);
    }
    return result;
  }

  /**
   * 批量查询博客对应的媒体列表（按 sortOrder 排序）
   * key = blogId, value = 该动态的 mediaList（已生成完整 url/previewUrl，且只保留 image/video）
   */
  private Map<Long, List<BlogBoardResponseV2DTO.MediaItem>> queryMediaListByBlogIds(Collection<Long> blogIds) {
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

    Map<Long, List<BlogBoardResponseV2DTO.MediaItem>> result = new HashMap<>();

    for (BlogMediaEntity bm : blogMediaList) {
      MediaEntity media = mediaMap.get(bm.getMediaId());
      if (media == null) continue;

      // 只允许 image / video（其它类型不返回）
      String mediaType = BlogConverter.toBoardV2MediaType(media.getMediaType());
      if (mediaType == null) continue;

      // url
      String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
      if (url == null || url.isBlank()) continue;

      BlogBoardResponseV2DTO.MediaItem item = new BlogBoardResponseV2DTO.MediaItem();
      item.setMediaType(mediaType);
      item.setUrl(url);

      // 可选字段：有就返回（对齐接口文档）
      item.setWidth(media.getWidth());
      item.setHeight(media.getHeight());
      item.setDuration(media.getDuration());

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
   * 只统计：status=1 且 is_deleted=0
   */
  private Map<Long, Integer> queryCommentCountByBlogIds(Collection<Long> blogIds) {
    if (blogIds == null || blogIds.isEmpty()) {
      return Collections.emptyMap();
    }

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

    Map<Long, Integer> map = new HashMap<>();
    for (Map<String, Object> row : rows) {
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

  // ===== 1. 公共动态看板 /api/blogs =====
  @Override
  public BlogBoardResponseDTO getBlogBoard(int page, int size, String sort) {

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();

    wrapper.eq(BlogEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildBoardResponseDTO(page, size, 0L, Collections.emptyList());
    }

    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);

    Set<Long> userIds = blogs.stream().map(BlogEntity::getUserId).collect(Collectors.toSet());
    List<UserEntity> userList = userMapper.selectBatchIds(userIds);

    Map<Long, AuthorInfoDTO> authorMap = (userList == null ? Collections.<UserEntity>emptyList() : userList)
      .stream()
      .collect(Collectors.toMap(UserEntity::getUserId, BlogConverter::toAuthorInfoDTO));

    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

    List<BlogBoardResponseDTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toBoardItemDTO(
        blog,
        authorMap.get(blog.getUserId()),
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        imagesMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    return BlogConverter.buildBoardResponseDTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }

  // ===== 1. 公共动态看板V2 /api/v2/blogs =====
  @Override
  public BlogBoardResponseV2DTO getBlogBoardV2(int page, int size, String sort) {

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

    // items：交给 converter 拼装
    List<BlogBoardResponseV2DTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toBoardItemV2DTO(
        blog,
        authorMap.get(blog.getUserId()),
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        mediaListMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    return BlogConverter.buildBoardResponseV2DTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }


  // ===== 2. 我的动态 /api/my/blogs =====
  @Override
  public MyBlogResponseDTO getMyBlogs(Long userId, int page, int size, String sort) {

    Page<BlogEntity> mpPage = new Page<>(page, size);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(BlogEntity::getUserId, userId)
      .eq(BlogEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());

    if ("time".equals(sort)) {
      wrapper.orderByDesc(BlogEntity::getPublishTime);
    }

    Page<BlogEntity> resultPage = blogMapper.selectPage(mpPage, wrapper);
    List<BlogEntity> blogs = resultPage.getRecords();

    if (blogs == null || blogs.isEmpty()) {
      return BlogConverter.buildMyBlogResponseDTO(page, size, 0L, Collections.emptyList());
    }

    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).toList();
    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(blogIds);
    Map<Long, Integer> commentCountMap = queryCommentCountByBlogIds(blogIds);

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

    // items：放进 converter 做转换
    List<MyBlogResponseV2DTO.BlogItem> items = blogs.stream()
      .map(blog -> BlogConverter.toMyBlogItemV2DTO(
        blog,
        commentCountMap.getOrDefault(blog.getBlogId(), 0),
        mediaListMap.getOrDefault(blog.getBlogId(), Collections.emptyList())
      ))
      .collect(Collectors.toList());

    log.info("getMyBlogsV2 done, userId={}, items={}", userId, items.size());

    return BlogConverter.buildMyBlogResponseV2DTO(
      (int) resultPage.getCurrent(),
      (int) resultPage.getSize(),
      resultPage.getTotal(),
      items
    );
  }


  // ===== 3. 动态详情 /api/blogs/{blogId} =====
  @Override
  public BlogDetailResponseDTO getBlogDetail(Long blogId) {
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null || Objects.equals(blog.getIsDeleted(), DeleteFlag.DELETED.getCode())) {
      return null;
    }

    UserEntity user = userMapper.selectById(blog.getUserId());
    AuthorInfoDTO author = (user == null) ? null : BlogConverter.toAuthorInfoDTO(user);

    LambdaQueryWrapper<CommentEntity> cqw = new LambdaQueryWrapper<>();
    cqw.eq(CommentEntity::getBlogId, blogId)
      .eq(CommentEntity::getStatus, BlogStatus.PUBLISHED)
      .eq(CommentEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());
    long commentCount = commentMapper.selectCount(cqw);

    Map<Long, List<String>> imagesMap = queryImagesByBlogIds(List.of(blogId));
    List<String> images = imagesMap.getOrDefault(blogId, Collections.emptyList());

    return BlogConverter.toDetailDTO(blog, author, (int) commentCount, images);
  }

  // ====== 发布动态：用远程分支（imageIdList） ======
  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogPostRespDTO postBlog(HttpServletRequest request, BlogPostRequestDTO dto) {

    Long currUserId = (Long) request.getAttribute("currUserId");
    if (currUserId == null || currUserId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "用户未登录");
    }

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

    // 远程分支方案：通过 imageIdList 关联媒体
    if (dto.getImageIdList() != null && dto.getImageIdList().length > 0) {

      if (dto.getImageIdList().length > 9) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "单次发布博客最多可关联9张图片");
      }

      int sortOrder = 1;
      for (Long imageId : dto.getImageIdList()) {
        if (imageId == null || imageId <= 0) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片ID不合法：" + imageId);
        }

        MediaEntity media = mediaMapper.selectById(imageId);
        if (media == null) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "图片不存在");
        }

        if (media.getUploaderId() == null || !Objects.equals(media.getUploaderId(), blog.getUserId())) {
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "存在非本人的图片ID，发布失败");
        }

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

    BlogPostRespDTO resp = new BlogPostRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(blog.getStatus());
    resp.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    return resp;
  }

  /**
   * 发布动态V2
   * /api/v2/blogs 服务
   */

  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogPostResponeseV2DTO postBlogV2(Long userId, BlogPostRequestV2DTO dto) {
      if (userId == null || userId <= 0) {
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "用户未登录");
      }

      log.info("开始插入动态数据");
      BlogEntity blog = new BlogEntity();
      // 无需设置is_deleted与is_edited字段，这两个字段具有默认值，发布动态时使用默认值
      // status字段也无需设置，这里设置是为以防万一
      // 未主动设置的字段均依赖于数据库设计，数据库变更此处代码就需要变动
      blog.setUserId(userId);
      blog.setContent(dto.getContent());
      blog.setPublishTime(LocalDateTime.now());
      blog.setStatus(BlogStatus.PUBLISHED);
      
      int inserCnt = blogMapper.insert(blog);
      if(inserCnt != 1) {
        log.error("动态数据插入失败");
        throw new BusinessException(ErrorCode.SERVER_ERROR.getCode(), "动态发布失败，请重试");
      }

      List<MediaObject> mediaList = dto.getMediaList();

      // 根据MediaList关联
      log.info("开始关联动态与媒体...");
      if(mediaList.size() > 9) {
        log.error("媒体数量与预期不一致");
        throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "单次发布博客最多可关联9个媒体");
      }

      String type = "text"; 

      for(int i = 0; i < mediaList.size(); i++) {
        MediaObject media =  mediaList.get(i);

        if(media.getMediaId() <= 0) {
          log.error("非法媒体ID: {}", media.getMediaId());
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "媒体ID不合法：" + media.getMediaId());
        }

        MediaEntity mediaEntity = mediaMapper.selectById(media.getMediaId());
        if(mediaEntity == null) {
          log.error("不存在此媒体: {}", media.getMediaId());
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "媒体不存在:" + media.getMediaId() );
        }

        if (mediaEntity.getUploaderId() == null || !Objects.equals(mediaEntity.getUploaderId(), blog.getUserId())) {
          log.error("存在非本人媒体{}, 发布失败", media.getMediaId());
          throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "存在非本人的图片ID，发布失败");
        }

        // 获取博客类型: 有图片类型为图片, 有视频类型为视频, 默认文本
        // text, image, video
        if(!"video".equals(type) && mediaEntity.getMediaType() == MediaTypeEnum.VIDEO) {
          type = "video";
        } else if(!"image".equals(type) && !"video".equals(type) && mediaEntity.getMediaType() == MediaTypeEnum.IMAGE) {
          type = "image";
        }

        BlogMediaEntity blogMedia = new BlogMediaEntity();
        blogMedia.setBlogId(blog.getBlogId());
        blogMedia.setMediaId(media.getMediaId());
        blogMedia.setSortOrder(i + 1); // 这里需要 +1, 因为顺序是从1开始索引的
        
        try {
          blogMediaMapper.insert(blogMedia);
        } catch (Exception e) {
          log.error("关联媒体{}错误, 动态发布失败", media.getMediaId());
          throw new BusinessException(ErrorCode.SERVER_ERROR, "动态发布失败");
        }
      }


      BlogPostResponeseV2DTO resp = new BlogPostResponeseV2DTO();
      resp.setBlogId(blog.getBlogId());
      resp.setStatus(blog.getStatus());
      resp.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
      resp.setBlogType(type);
      return resp;
  }


  // ====== 删除动态：用远程分支（BlogStatus.DELETED） ======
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

    LambdaUpdateWrapper<BlogEntity> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(BlogEntity::getBlogId, blogId)
      .set(BlogEntity::getIsDeleted, 1)
      .set(BlogEntity::getStatus, BlogStatus.DELETED)
      .set(BlogEntity::getUpdateTime, LocalDateTime.now());
    blogMapper.update(null, updateWrapper);

    LambdaUpdateWrapper<CommentEntity> commentWrapper = new LambdaUpdateWrapper<>();
    commentWrapper.eq(CommentEntity::getBlogId, blogId)
      .set(CommentEntity::getIsDeleted, 1)
      .set(CommentEntity::getStatus, 0)
      .set(CommentEntity::getUpdateTime, LocalDateTime.now());
    commentMapper.update(null, commentWrapper);

    BlogDeleteRespDTO resp = new BlogDeleteRespDTO();
    resp.setBlogId(blog.getBlogId());
    resp.setStatus(BlogStatus.DELETED);
    return resp;
  }

  @Override
  @Transactional // 目前操作简单, 这里加事务是为了方便以后扩展
  public BlogUpdateResponeseDTO updatePost(Long userId, Long blogId, BlogUpdateRequestDTO dto) {
    if (userId == null || userId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "userId 不合法");
    }
    if (blogId == null || blogId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "blogId 不合法");
    }
    if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "content 不能为空");
    }

    log.info("开始查询动态{}...", blogId);
    LambdaQueryWrapper<BlogEntity> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(BlogEntity::getBlogId, blogId); // MP会自动过滤已经被逻辑删除的动态，因此这里只用blogId作为条件
     
    BlogEntity blog = blogMapper.selectOne(wrapper);

    if(blog == null) {
      log.error("动态查询失败, 动态{}不存在", blogId);
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在");
    }

    if(!Objects.equals(blog.getUserId(), userId)) {
      log.error("用户{}不是动态{}的作者, 因此无法编辑此动态", userId, blogId);
      throw new BusinessException(ErrorCode.UNAUTHORIZED, "无权限编辑此动态");
    }

    LocalDateTime baseTime = blog.getPublishTime() != null ? blog.getPublishTime() : blog.getCreateTime();
    if (baseTime == null) {
      log.error("数据库异常, 动态{}缺少发布时间/创建时间", blogId);
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }

    LocalDateTime now = LocalDateTime.now();
    if (baseTime.plusHours(24).isBefore(now)) {
      log.warn("无法编辑动态{}, 因为已超过24h编辑时间范围", blogId);
      throw new BusinessException(ErrorCode.BLOG_EDIT_EXPIRED);
    }

    String newContent = dto.getContent().trim();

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

    BlogUpdateResponeseDTO updateResult = new BlogUpdateResponeseDTO();
    updateResult.setBlogId(blogId);
    updateResult.setContent(newContent);
    updateResult.setUpdatedTime(DateFormatUtils.formatLocalDateTime(now));
    updateResult.setIsEdited(true);
    return updateResult;
  }
}
