package cn.szu.app.service.admin.impl;

import static cn.szu.app.common.enums.ErrorCode.ACCOUNT_DISABLED;
import static cn.szu.app.common.enums.ErrorCode.ACCOUNT_NOT_FOUND;
import static cn.szu.app.common.enums.ErrorCode.ACCOUNT_PASSWORD_ERROR;
import static cn.szu.app.common.enums.ErrorCode.PARAM_INVALID;
import static cn.szu.app.common.enums.ErrorCode.SERVER_ERROR;
import static cn.szu.app.common.enums.ErrorCode.UNAUTHORIZED;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import cn.szu.app.common.enums.*;
import cn.szu.app.model.dto.admin.*;
import cn.szu.app.model.dto.blog.BlogUpdateResponeseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.common.utils.PasswordUtil;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.common.utils.UrlGenerator;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.mapper.AdminMapper;
import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.BlogMediaMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.MediaMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.blog.BlogConverter;
import cn.szu.app.model.dto.blog.BlogDeleteRespDTO;
import cn.szu.app.model.entity.AdminEntity;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.BlogMediaEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.MediaEntity;
import cn.szu.app.model.entity.UserEntity;
import cn.szu.app.service.admin.AdminService;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

  private final AdminMapper adminMapper;
  private final TokenManager tokenManager;
  private final TokenGenerator tokenGenerator;
  private final UserMapper userMapper;
  private final BlogMapper blogMapper;
  private final CommentMapper commentMapper;
  private final MediaMapper mediaMapper;
  private final BlogMediaMapper blogMediaMapper;
  private final UploadProperties uploadProperties;

  public AdminServiceImpl(AdminMapper adminMapper, TokenManager tokenManager, TokenGenerator tokenGenerator,
      UserMapper userMapper, BlogMapper blogMapper, CommentMapper commentMapper, MediaMapper mediaMapper,
      BlogMediaMapper blogMediaMapper, UploadProperties uploadProperties) {
    this.adminMapper = adminMapper;
    this.tokenManager = tokenManager;
    this.tokenGenerator = tokenGenerator;
    this.userMapper = userMapper;
    this.blogMapper = blogMapper;
    this.commentMapper = commentMapper;
    this.mediaMapper = mediaMapper;
    this.blogMediaMapper = blogMediaMapper;
    this.uploadProperties = uploadProperties;
  }

  /**
   * 管理员登录业务
   *
   * @param dto 管理员登录请求体
   * @return token 生成的管理员token
   */
  @Override
  public String login(AdminLoginRequestDTO dto) {

    // 验证用户名和密码是否正确
    LambdaQueryWrapper<AdminEntity> queryWrapper = new LambdaQueryWrapper<AdminEntity>()
        .eq(AdminEntity::getAccount, dto.getLoginIdentifier());
    AdminEntity admin = adminMapper.selectOne(queryWrapper);

    if (admin == null) {
      throw new BusinessException(ACCOUNT_NOT_FOUND);
    }

    if (admin.getStatus() == AdminStatus.DISABLED) {
      throw new BusinessException(ACCOUNT_DISABLED);
    }

    if (!PasswordUtil.matches(dto.getPassword(), admin.getPasswordHash())) {
      throw new BusinessException(ACCOUNT_PASSWORD_ERROR);
    }

    // 生成token
    String token = tokenGenerator.generateToken();
    tokenManager.storeAdminToken(token, admin.getAdminId());

    return token;
  }

  /**
   * 获取token对应的id
   *
   * @param token 管理员token
   * @return token对应的id
   */
  @Override
  public Long getAdminIdByToken(String token) {

    if (!tokenManager.checkToken(token)) {
      throw new BusinessException(UNAUTHORIZED);
    }

    SessionInfo sessionInfo = tokenManager.getSession(token);
    return sessionInfo.getSubjectId();
  }

  /**
   * 获取token对应的用户名
   *
   * @param token 管理员token
   * @return token对应的用户名
   */
  @Override
  public String getAccountByToken(String token) {

    if (!tokenManager.checkToken(token)) {
      throw new BusinessException(UNAUTHORIZED);
    }

    SessionInfo sessionInfo = tokenManager.getSession(token);
    AdminEntity admin = adminMapper.selectById(sessionInfo.getSubjectId());

    return admin.getAccount();
  }

  /**
   * 获取表格动态数据
   *
   * @param request
   * @param page             分页参数
   * @param size             分页参数
   * @param status           筛选用户状态
   * @param startTime        筛选起始时间
   * @param endTime          结束时间
   * @param sort             返回数据排序方法
   * @param publisherKeyword 模糊搜索关键词
   * @return 携带分页数据的dto
   */
  @Override
  public AdminBlogPageResponseDTO getBlogPage(
      HttpServletRequest request,
      int page,
      int size,
      String status,
      String startTime,
      String endTime,
      String sort,
      String publisherKeyword) {

    log.info("开始获取分页数据，入参：page={}, size={}, status={}, startTime={}, endTime={}, sort={}, publisherKeyword={}",
        page, size, status, startTime, endTime, sort, publisherKeyword);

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

    // 状态筛选
    if (StringUtils.hasText(status)) {
      try {
        BlogStatus blogStatus = BlogStatus.valueOf(status);
        wrapper.eq(BlogEntity::getStatus, blogStatus);
      } catch (IllegalArgumentException e) {
        log.error("状态参数解析失败，status={}，异常信息：{}", status, e.getMessage());
        throw new BusinessException(PARAM_INVALID);
      }
    } else {
      log.info("未传入状态筛选参数");
    }

    // 时间范围筛选
    if (StringUtils.hasText(startTime)) {
      try {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate startDate = LocalDate.parse(startTime, formatter);
        LocalDateTime start = startDate.atStartOfDay();
        wrapper.ge(BlogEntity::getPublishTime, start);
      } catch (Exception e) {
        log.error("起始时间解析失败，startTime={}，异常信息：{}", startTime, e.getMessage());
        throw new BusinessException(PARAM_INVALID);
      }
    } else {
      log.info("未传入起始时间参数");
    }

    if (StringUtils.hasText(endTime)) {
      try {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate endDate = LocalDate.parse(endTime, formatter);
        LocalDateTime end = endDate.atTime(23, 59, 59);
        wrapper.le(BlogEntity::getPublishTime, end);
      } catch (Exception e) {
        log.error("结束时间解析失败，endTime={}，异常信息：{}", endTime, e.getMessage());
        throw new BusinessException(PARAM_INVALID);
      }
    } else {
      log.info("未传入结束时间参数");
    }

    // 发布者关键字筛选 (需关联用户表)
    if (StringUtils.hasText(publisherKeyword)) {
      LambdaQueryWrapper<UserEntity> userWrapper = new LambdaQueryWrapper<>();
      userWrapper.like(UserEntity::getNickname, publisherKeyword)
          .or()
          .like(UserEntity::getAccount, publisherKeyword);
      List<UserEntity> users = userMapper.selectList(userWrapper);
      if (users.isEmpty()) {
        // 没有匹配的用户，直接返回空结果
        log.info("没有和关键字匹配的用户");
        return buildEmptyResponse(page, size);
      }
      Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
      wrapper.in(BlogEntity::getUserId, userIds);
    } else {
      log.info("未传入发布者关键词");
    }

    // 排序处理
    if ("time".equals(sort)) {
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

    // 获取评论数
    List<Long> blogIds = blogs.stream().map(BlogEntity::getBlogId).collect(Collectors.toList());

    QueryWrapper<CommentEntity> commentQw = new QueryWrapper<>();
    commentQw.in("blog_id", blogIds);
    commentQw.eq("status", CommentStatus.ENABLED);
    commentQw.eq("is_deleted", DeleteFlag.NOT_DELETED.getCode());
    commentQw.select("blog_id AS blogId", "COUNT(1) AS cnt");
    commentQw.groupBy("blog_id");

    List<Map<String, Object>> commentCountMaps = commentMapper.selectMaps(commentQw);

    Map<Long, Integer> commentCountMap = commentCountMaps.stream()
        .collect(Collectors.toMap(
            m -> Long.valueOf(m.get("blogId").toString()),
            m -> Integer.valueOf(m.get("cnt").toString()),
            (existing, replacement) -> replacement,
            // 兜底：如果无数据，返回空HashMap（可选）
            HashMap::new));
    log.info("评论数查询完成，共查询到{}个动态的评论数", commentCountMap.size());

    // 转换为响应DTO
    List<AdminBlogPageResponseDTO.BlogItem> blogItems = blogs.stream().map(blog -> {
      AdminBlogPageResponseDTO.BlogItem item = new AdminBlogPageResponseDTO.BlogItem();
      item.setBlogId(blog.getBlogId());

      // 设置发布者信息
      UserEntity user = userMap.get(blog.getUserId());
      if (user != null) {
        AdminBlogPageResponseDTO.PublisherInfoDTO publisher = new AdminBlogPageResponseDTO.PublisherInfoDTO();
        publisher.setUserId(user.getUserId());
        publisher.setNickname(user.getNickname());
        publisher.setAccount(user.getAccount());
        item.setPublisher(publisher);
      } else {
        log.warn("动态ID={}的发布者ID={}未查询到用户信息", blog.getBlogId(), blog.getUserId());
      }

      // 设置内容摘要（截取50字）
      String content = blog.getContent();
      if (content != null) {
        item.setContentPreview(content.length() > 50 ? content.substring(0, 50) : content);
      }

      // 设置其他字段
      item.setPublishTime(DateFormatUtils.formatLocalDate(blog.getPublishTime()));
      item.setStatus(blog.getStatus().name());
      item.setLikeCount(0); // 预留字段，默认0
      item.setCommentCount(commentCountMap.getOrDefault(blog.getBlogId(), 0));

      return item;
    }).collect(Collectors.toList());

    // 6. 构建并返回分页结果
    AdminBlogPageResponseDTO responseDTO = new AdminBlogPageResponseDTO();
    responseDTO.setBlogList(blogItems);
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal((int) resultPage.getTotal()); // 转换为int类型

    log.info("分页数据查询完成，最终返回：总条数={}，当前页数据条数={}",
        responseDTO.getTotal(), responseDTO.getBlogList().size());

    return responseDTO;
  }

  // 构建空响应
  private AdminBlogPageResponseDTO buildEmptyResponse(int page, int size) {
    AdminBlogPageResponseDTO responseDTO = new AdminBlogPageResponseDTO();
    responseDTO.setBlogList(List.of());
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal(0);
    return responseDTO;
  }

  /**
   * 单删动态
   *
   * @param blogId
   * @return BlogDeleteRespDTO 删除结果
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public BlogDeleteRespDTO deleteBlog(Long blogId) {
    // 前置校验：ID合法性
    if (blogId == null || blogId <= 0) {
      log.warn("删除动态失败：动态ID不合法，blogId={}", blogId);
      throw new BusinessException(PARAM_INVALID.getCode(), "动态ID不合法");
    }

    // 查询动态是否存在
    BlogEntity blog = blogMapper.selectById(blogId);
    if (blog == null) {
      log.warn("动态id={}不存在或已被删除", blogId);
      throw new BusinessException(PARAM_INVALID.getCode(), "动态不存在或已被删除");
    }

    try {
      // 动态删除
      blog.setStatus(BlogStatus.DELETED);
      int blogDeleteCount = blogMapper.deleteById(blogId);
      if (blogDeleteCount != 1) {
        log.error("动态id={}删除失败，影响行数为{}", blogId, blogDeleteCount);
        throw new BusinessException(SERVER_ERROR.getCode(), "动态删除失败");
      }
      log.info("动态id={}已成功逻辑删除", blogId);

      // 级联删除评论
      QueryWrapper<CommentEntity> commentQueryWrapper = new QueryWrapper<>();
      commentQueryWrapper.eq("blog_id", blogId);
      int commentDeleteCount = commentMapper.delete(commentQueryWrapper);
      log.info("动态id={}的评论已成功逻辑删除，影响{}条评论", blogId, commentDeleteCount);

    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      // 捕获数据库异常
      log.error("删除动态id={}时发生数据库操作异常", blogId, e);
      throw new BusinessException(SERVER_ERROR.getCode(), "删除动态过程中发生错误，请稍后重试");
    }

    // 5. 构建返回结果
    BlogDeleteRespDTO dto = new BlogDeleteRespDTO();
    dto.setDeleted(true);
    return dto;
  }

  /**
   * 获取单条动态详情
   *
   * @param blogId
   * @return 动态详情
   */
  @Override
  public AdminBlogDetailResponseDTO getBlogDetail(Long blogId) {

    // 前置校验：ID合法性
    if (blogId == null || blogId <= 0) {
      log.warn("动态ID不合法，blogId={}", blogId);
      throw new BusinessException(PARAM_INVALID.getCode(), "动态ID不合法");
    }
    // 查询博客基本信息
    BlogEntity blogEntity = blogMapper.selectById(blogId);
    if (blogEntity == null) {
      log.warn("动态不存在，blogId={}", blogId);
      throw new BusinessException(PARAM_INVALID.getCode(), "动态不存在");
    }

    // 查询发布者信息
    UserEntity userEntity = userMapper.selectById(blogEntity.getUserId());
    if (userEntity == null) {
      log.warn("动态发布者不存在，userId={}", blogEntity.getUserId());
      throw new BusinessException(PARAM_INVALID.getCode(), "发布者信息不存在");
    }

    // 转换发布者信息
    AdminBlogPageResponseDTO.PublisherInfoDTO publisher = new AdminBlogPageResponseDTO.PublisherInfoDTO();
    publisher.setUserId(userEntity.getUserId());
    publisher.setNickname(userEntity.getNickname());
    publisher.setAccount(userEntity.getAccount());

    // 查询媒体资源关联关系
    QueryWrapper<BlogMediaEntity> blogMediaQuery = new QueryWrapper<>();
    blogMediaQuery.eq("blog_id", blogId)
        .orderByAsc("sort_order");
    List<BlogMediaEntity> blogMediaEntities = blogMediaMapper.selectList(blogMediaQuery);

    List<AdminBlogDetailResponseDTO.MediaInfoDTO> mediaList = new ArrayList<>();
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

        AdminBlogDetailResponseDTO.MediaInfoDTO mediaInfo = new AdminBlogDetailResponseDTO.MediaInfoDTO();
        mediaInfo.setMediaType(BlogConverter.toBoardV2MediaType(media.getMediaType()));
        mediaInfo.setMediaId(media.getMediaId());
        mediaInfo.setUrl(UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties));
        mediaInfo.setPreviewUrl(UrlGenerator.makeResourseUrl(media.getPreviewPath(), uploadProperties));
        mediaInfo.setWidth(media.getWidth() != null ? String.valueOf(media.getWidth()) : "");
        mediaInfo.setHeight(media.getHeight() != null ? String.valueOf(media.getHeight()) : "");
        mediaInfo.setDuration(media.getDuration() != null ? media.getDuration() : 0);

        mediaList.add(mediaInfo);
      }
    }

    // 查询评论数
    QueryWrapper<CommentEntity> commentWrapper = new QueryWrapper<>();
    commentWrapper.eq("blog_id", blogId)
        .eq("status", CommentStatus.ENABLED)
        .eq("is_deleted", DeleteFlag.NOT_DELETED.getCode());
    Long commentCount = commentMapper.selectCount(commentWrapper);

    // 组装返回结果
    AdminBlogDetailResponseDTO responseDTO = new AdminBlogDetailResponseDTO();
    responseDTO.setBlogId(blogEntity.getBlogId());
    responseDTO.setPublisher(publisher);
    responseDTO.setContent(blogEntity.getContent());
    responseDTO.setMediaList(mediaList);
    responseDTO.setStatus(blogEntity.getStatus().name());
    responseDTO.setLikeCount(0L);
    responseDTO.setCommentCount(commentCount);
    responseDTO.setPublishTime(DateFormatUtils.formatLocalDateTime(blogEntity.getPublishTime()));
    responseDTO.setUpdatedTime(DateFormatUtils.formatLocalDateTime(blogEntity.getUpdateTime()));
    responseDTO.setDeleted(blogEntity.getIsDeleted() == DeleteFlag.DELETED.getCode());

    return responseDTO;
  }

  /**
   * 获取用户详情
   *
   * @param userId 用户ID
   * @return 用户详情DTO
   */
  @Override
  public AdminUserDetailDTO getUserDetail(Long userId) {
    // 前置校验：ID合法性
    if (userId == null || userId <= 0) {
      log.warn("用户ID不合法，userId={}", userId);
      throw new BusinessException(PARAM_INVALID.getCode(), "用户ID不合法");
    }
    // 查询用户信息
    UserEntity userEntity = userMapper.selectById(userId);
    if (userEntity == null || userEntity.getIsDeleted() == DeleteFlag.DELETED.getCode()) {
      log.warn("用户不存在或已被删除，userId={}", userId);
      throw new BusinessException(ACCOUNT_NOT_FOUND);
    }
    // 构建返回结果
    AdminUserDetailDTO responseDTO = new AdminUserDetailDTO();
    responseDTO.setUserId(userEntity.getUserId());
    responseDTO.setAccount(userEntity.getAccount());
    responseDTO.setNickname(userEntity.getNickname());
    // 手机号码加密显示，中间4位用*代替
    String phoneNumber = userEntity.getPhoneNumber();
    if (phoneNumber != null && phoneNumber.length() == 11) {
      responseDTO.setPhoneMasked(phoneNumber.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
    } else {
      responseDTO.setPhoneMasked(phoneNumber);
    }
    responseDTO.setRegisterTime(DateFormatUtils.formatLocalDateTime(userEntity.getRegistrationDate()));
    // 用户状态：1-正常，0-禁用，null时默认正常
    responseDTO.setIsDisabled(userEntity.getUserState() != null && userEntity.getUserState() == 0);
    return responseDTO;
  }

  /**
   * 获取用户分页列表
   *
   * @param page
   * @param size
   * @param keyword
   * @param sort
   * @return
   */
  @Override
  public AdminUserListResponseDTO getUserList(
      int page,
      int size,
      String keyword,
      String sort) {
    log.info("开始获取用户列表，入参：page={}, size={}, keyword={}, sort={}", page, size, keyword, sort);
    // 分页参数校验
    if (page < 1) {
      log.warn("分页参数page={}不合法，已修正为1", page);
      page = 1;
    }
    if (size < 1 || size > 100) {
      log.warn("分页参数size={}不合法（范围1-100），已修正为15", size);
      size = 15;
    }
    // 构建分页对象
    Page<UserEntity> mpPage = new Page<>(page, size);
    log.info("分页对象构建完成，当前页：{}，每页条数：{}", mpPage.getCurrent(), mpPage.getSize());
    // 构建查询条件
    LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
    // 关键字筛选
    if (StringUtils.hasText(keyword)) {
      wrapper.like(UserEntity::getAccount, keyword)
          .or()
          .like(UserEntity::getNickname, keyword);
    }
    // 排序处理：只支持time排序，其他参数默认按time处理
    if ("time".equals(sort)) {
      wrapper.orderByDesc(UserEntity::getRegistrationDate);
    } else {
      // 默认按注册时间倒序
      wrapper.orderByDesc(UserEntity::getRegistrationDate);
      log.warn("不支持的排序参数: {}", sort);
    }
    // 执行分页查询
    Page<UserEntity> resultPage = userMapper.selectPage(mpPage, wrapper);
    List<UserEntity> users = resultPage.getRecords();
    if (users.isEmpty()) {
      log.info("当前查询条件下无用户数据");
      return buildEmptyUserResponse(page, size);
    }
    // 转换为响应DTO
    List<AdminUserListResponseDTO.User> userItems = users.stream()
        .map(this::convertToUserItem)
        .collect(Collectors.toList());
    // 构建并返回分页结果
    AdminUserListResponseDTO responseDTO = new AdminUserListResponseDTO();
    responseDTO.setUserList(userItems);
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal(resultPage.getTotal());
    log.info("用户列表查询完成，最终返回：总条数={}，当前页数据条数={}",
        responseDTO.getTotal(), responseDTO.getUserList().size());
    return responseDTO;
  }

  // 构建空响应
  private AdminUserListResponseDTO buildEmptyUserResponse(int page, int size) {
    AdminUserListResponseDTO responseDTO = new AdminUserListResponseDTO();
    responseDTO.setUserList(List.of());
    responseDTO.setPage(page);
    responseDTO.setSize(size);
    responseDTO.setTotal(0L);
    return responseDTO;
  }

  // 转换用户实体为响应项
  private AdminUserListResponseDTO.User convertToUserItem(UserEntity user) {
    AdminUserListResponseDTO.User item = new AdminUserListResponseDTO.User();
    item.setUserId(user.getUserId());
    item.setAccount(user.getAccount());
    item.setNickname(user.getNickname());
    // 将userState转换为isDisabled：0表示禁用，1表示启用
    item.setIsDisabled(user.getUserState() != null && user.getUserState() == 0);
    item.setRegisterTime(DateFormatUtils.formatLocalDateTime(user.getRegistrationDate()));
    return item;
  }

  /**
   * 更新用户状态（封禁/取消封禁）
   *
   * @param userId     用户ID
   * @param requestDTO 包含更新状态的请求参数
   * @return 更新结果
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public AdminUserStatusUpdateResponseDTO updateUserStatus(Long userId, AdminUserStatusUpdateRequestDTO requestDTO) {
    // 前置校验：ID合法性
    if (userId == null || userId <= 0) {
      log.warn("用户ID不合法，userId={}", userId);
      throw new BusinessException(PARAM_INVALID.getCode(), "用户ID不合法");
    }

    // 校验请求参数
    if (requestDTO == null || requestDTO.getIsDisabled() == null) {
      log.warn("请求参数不合法，requestDTO={}", requestDTO);
      throw new BusinessException(PARAM_INVALID.getCode(), "请求参数不合法");
    }

    // 查询用户是否存在
    UserEntity userEntity = userMapper.selectById(userId);
    if (userEntity == null || userEntity.getIsDeleted() == DeleteFlag.DELETED.getCode()) {
      log.warn("用户不存在或已被删除，userId={}", userId);
      throw new BusinessException(ACCOUNT_NOT_FOUND);
    }

    try {
      // 更新用户状态
      userEntity.setUserState(requestDTO.getIsDisabled() ? 0 : 1); // 1: 正常, 0: 禁用
      userEntity.setUpdateTime(LocalDateTime.now());

      int updateCount = userMapper.updateById(userEntity);
      if (updateCount == 0) {
        log.error("更新用户状态失败，userId={}，影响行数={}", userId, updateCount);
        throw new BusinessException(SERVER_ERROR.getCode(), "更新用户状态失败");
      }

      log.info("更新用户状态成功，userId={}，isDisabled={}", userId, requestDTO.getIsDisabled());

      // 构建返回结果
      AdminUserStatusUpdateResponseDTO responseDTO = new AdminUserStatusUpdateResponseDTO();
      responseDTO.setUserId(userId);
      responseDTO.setIsDisabled(requestDTO.getIsDisabled());
      responseDTO.setUpdateTime(DateFormatUtils.formatLocalDateTime(userEntity.getUpdateTime()));

      return responseDTO;

    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      // 捕获数据库异常
      log.error("更新用户状态时发生数据库操作异常，userId={}", userId, e);
      throw new BusinessException(SERVER_ERROR.getCode(), "更新用户状态过程中发生错误，请稍后重试");
    }
  }
  /**
   * 批量用户状态管理
   *
   * @param userIds
   * @return
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public AdminUserBatchStatusResponseDTO setUserBatchStatus(List<Long> userIds, Boolean isDisabled) {
    // 参数校验
    if (CollectionUtils.isEmpty(userIds)) {
      log.warn("用户列表为空");
      throw new BusinessException(PARAM_INVALID, "用户ID列表不能为空");
    }

    // 验证用户是否存在
    List<UserEntity> existUsers = userMapper.selectBatchIds(userIds);
    if (CollectionUtils.isEmpty(existUsers)) {
      log.warn("所有用户id不存在");
      throw new BusinessException(ACCOUNT_NOT_FOUND, "所有用户ID均不存在");
    }

    // 提取存在的用户ID，用于后续更新
    Set<Long> existUserIds = existUsers.stream()
      .map(UserEntity::getUserId)
      .collect(Collectors.toSet());

    // 处理不存在的用户ID
    List<Long> notExistIds = userIds.stream()
      .filter(id -> !existUserIds.contains(id))
      .collect(Collectors.toList());
    if (!CollectionUtils.isEmpty(notExistIds)) {
      log.warn("批量更新用户状态时存在不存在的用户ID: {}", notExistIds);
    }

    // 批量更新用户状态（使用普通UpdateWrapper）
    UpdateWrapper<UserEntity> updateWrapper = new UpdateWrapper<>();
    updateWrapper.in("user_id", existUserIds)
      .set("user_state", isDisabled ? 0 : 1)  // 0-禁用，1-正常
      .set("update_time", LocalDateTime.now());  // 手动更新时间

    int updateCount = userMapper.update(null, updateWrapper);
    if (updateCount <= 0) {
      log.warn("批量更新用户状态失败");
      throw new BusinessException(SERVER_ERROR, "批量更新用户状态失败");
    }

    // 组装返回结果
    List<AdminUserBatchStatusResponseDTO.UserStatus> userStatusList = existUsers.stream()
      .map(user -> {
        AdminUserBatchStatusResponseDTO.UserStatus status = new AdminUserBatchStatusResponseDTO.UserStatus();
        status.setUserId(user.getUserId());
        status.setIsDisabled(isDisabled);
        status.setUpdateTime(DateFormatUtils.formatLocalDateTime(user.getUpdateTime()));
        return status;
      })
      .collect(Collectors.toList());

    AdminUserBatchStatusResponseDTO result = new AdminUserBatchStatusResponseDTO();
    result.setUserList(userStatusList);

    return result;
  }

  /**
   * 批量删除动态
   *
   * @param blogIds
   * @return 删除动态数
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public AdminBlogBatchDeleteResponseDTO deleteBlogBatch(List<Long> blogIds) {

    // 参数校验
    if (blogIds == null || blogIds.isEmpty()) {
      log.warn("动态id列表为空");
      throw new BusinessException(PARAM_INVALID.getCode(), "动态ID列表不能为空");
    }
    for (Long blogId : blogIds) {
      if (blogId == null || blogId <= 0) {
        log.warn("动态ID{}不合法", blogId);
        throw new BusinessException(PARAM_INVALID.getCode(), "动态ID不合法: " + blogId);
      }
    }
    int deletedCount = 0;

    try {
      // 查询有效的动态（未被删除且存在）
      QueryWrapper<BlogEntity> queryWrapper = new QueryWrapper<>();
      queryWrapper.in("blog_id", blogIds)
        .eq("is_deleted", DeleteFlag.NOT_DELETED.getCode());
      List<BlogEntity> validBlogs = blogMapper.selectList(queryWrapper);

      if (validBlogs.isEmpty()) {
        AdminBlogBatchDeleteResponseDTO response = new AdminBlogBatchDeleteResponseDTO();
        response.setDeletedCount(0);
        log.info("列表中没有未删除的动态");
        return response;
      }

      // 提取有效动态ID
      List<Long> validBlogIds = validBlogs.stream()
        .map(BlogEntity::getBlogId)
        .collect(Collectors.toList());

      // 级联删除评论
      QueryWrapper<CommentEntity> commentWrapper = new QueryWrapper<>();
      commentWrapper.in("blog_id", validBlogIds);
      commentMapper.delete(commentWrapper);

      // 5. 批量逻辑删除动态
      UpdateWrapper<BlogEntity> updateWrapper = new UpdateWrapper<>();
      updateWrapper.in("blog_id", validBlogIds);
      updateWrapper.set("status", BlogStatus.DELETED.getCode());

      QueryWrapper<BlogEntity> blogDeleteWrapper = new QueryWrapper<>();
      blogDeleteWrapper.in("blog_id", validBlogIds);
      deletedCount = blogMapper.delete(blogDeleteWrapper);

      //验证删除结果
      if (deletedCount <= 0) {
        throw new BusinessException(SERVER_ERROR.getCode(), "批量删除动态失败");
      }

    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      log.error("数据库操作异常", e);
      throw new BusinessException(SERVER_ERROR.getCode(), "删除动态过程中发生错误，请稍后重试");
    }

    log.info("已成功删除{}条动态", deletedCount);
    AdminBlogBatchDeleteResponseDTO result = new AdminBlogBatchDeleteResponseDTO();
    result.setDeletedCount(deletedCount);

    return result;
  }

  /** 动态编辑
   *
   * @param blogId
   * @param dto
   * @return 更新结果
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public AdminBlogEditResponseDTO editBlog(Long blogId, AdminBlogEditRequestDTO dto) {

    if (blogId == null || blogId <= 0) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "blogId 不合法");
    }
    if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "content 不能为空");
    }
    if (dto.getStatus() < 0 || dto.getStatus() > 3) {
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "status 不合法");
    }

    log.info("开始查询动态{}...", blogId);
    QueryWrapper<BlogEntity> wrapper = new QueryWrapper<>();
    wrapper.eq("blog_id", blogId);

    BlogEntity blog = blogMapper.selectOne(wrapper);

    if(blog == null) {
      log.error("动态查询失败, 动态{}不存在", blogId);
      throw new BusinessException(ErrorCode.PARAM_INVALID.getCode(), "动态不存在");
    }

    String newContent = dto.getContent().trim();

    LocalDateTime now = LocalDateTime.now();
    UpdateWrapper<BlogEntity> updateWrapper = new UpdateWrapper<>();
    updateWrapper.eq("blog_id", blogId)
      .set("content", newContent)
      .set("status", dto.getStatus())
      .set("is_edited", 1)
      .set("update_time", now);

    int row = blogMapper.update(null, updateWrapper);
    if (row != 1) {
      log.error("修改动态{}失败, 数据库异常, affectedRows={}", blogId, row);
      throw new BusinessException(ErrorCode.SERVER_ERROR);
    }

    log.info("更新动态 {} 完毕", blogId);

    AdminBlogEditResponseDTO updateResult = new AdminBlogEditResponseDTO();
    updateResult.setBlogId(blogId);
    updateResult.setUpdatedTime(DateFormatUtils.formatLocalDateTime(now));

    return updateResult;
  }

}
