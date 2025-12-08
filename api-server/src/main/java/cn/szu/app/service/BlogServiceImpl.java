package cn.szu.app.service;

import cn.szu.app.mapper.BlogMapper;
import cn.szu.app.mapper.CommentMapper;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.dto.*;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.CommentEntity;
import cn.szu.app.model.entity.UserEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BlogServiceImpl implements BlogService {

  private final BlogMapper blogMapper;
  private final CommentMapper commentMapper;
  private final UserMapper userMapper;

  public BlogServiceImpl(BlogMapper blogMapper,
                         CommentMapper commentMapper,
                         UserMapper userMapper) {
    this.blogMapper = blogMapper;
    this.commentMapper = commentMapper;
    this.userMapper = userMapper;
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
      wrapper.orderByDesc(BlogEntity::getPublishedTime);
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
        dto.setPublishTime(formatTime(blog.getPublishedTime()));
        dto.setCommentCount(
          commentCountMap.getOrDefault(blog.getBlogId(), 0)
        );
        dto.setAuthor(authorMap.get(blog.getUserId()));
        // 媒体部分暂时没接表，先返回空列表
        dto.setImages(Collections.emptyList());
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
      wrapper.orderByDesc(BlogEntity::getPublishedTime);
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
        dto.setPublishTime(formatTime(blog.getPublishedTime()));
        dto.setCommentCount(
          commentCountMap.getOrDefault(blog.getBlogId(), 0)
        );
        dto.setImages(Collections.emptyList()); // 暂时无图片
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
    if (blog == null || Boolean.TRUE.equals(blog.getIsDeleted())) {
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
    dto.setImages(Collections.emptyList());  // 暂时无图片
    dto.setAuthor(authorDTO);
    dto.setCommentCount((int) commentCount);
    dto.setPublishTime(formatTime(blog.getPublishedTime()));

    return dto;
  }

  // ===== 把 UserEntity 转成 AuthorDTO 的小工具 =====
  private AuthorDTO toAuthorDTO(UserEntity user) {
    AuthorDTO dto = new AuthorDTO();
    dto.setUserId(user.getUserId());
    dto.setNickname(user.getNickName());
    // 这里根据你的字段名改，比如 avatar / avatarUrl
    dto.setAvatar(user.getAvatar());
    return dto;
  }
}
