package cn.szu.app.model.converter;

import cn.szu.app.model.dto.AuthorDTO;
import cn.szu.app.model.dto.BlogBoardItemDTO;
import cn.szu.app.model.dto.BlogBoardPageDTO;
import cn.szu.app.model.dto.BlogDetailDTO;
import cn.szu.app.model.dto.MyBlogItemDTO;
import cn.szu.app.model.dto.MyBlogPageDTO;
import cn.szu.app.model.entity.BlogEntity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Blog 相关 Entity <-> DTO 转换
 */
public class BlogConverter {

  /** 时间字符串格式，可以根据前端约定再改 */
  private static final DateTimeFormatter DEFAULT_TIME_FORMATTER =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /**
   * 把实体里的时间（LocalDateTime / Timestamp / 其他）统一转成字符串
   */
  private static String formatTime(Object time) {
    if (time == null) {
      return null;
    }
    if (time instanceof LocalDateTime ldt) {
      return ldt.format(DEFAULT_TIME_FORMATTER);
    }
    if (time instanceof Timestamp ts) {
      return ts.toLocalDateTime().format(DEFAULT_TIME_FORMATTER);
    }
    // 兜底：直接 toString
    return time.toString();
  }

  /**
   * BlogEntity -> 看板列表中的单条 BlogBoardItemDTO
   *
   * @param blog         动态实体
   * @param author       作者信息
   * @param commentCount 评论数量
   * @param images       图片 URL 列表（暂无可传 Collections.emptyList()）
   */
  public static BlogBoardItemDTO toBoardItemDTO(BlogEntity blog,
                                                AuthorDTO author,
                                                int commentCount,
                                                List<String> images) {
    if (blog == null) {
      return null;
    }
    BlogBoardItemDTO dto = new BlogBoardItemDTO();
    dto.setBlogId(blog.getBlogId());
    dto.setAuthor(author);
    dto.setContent(blog.getContent());
    dto.setCommentCount(commentCount); // Integer
    dto.setPublishTime(formatTime(blog.getPublishedTime()));
    dto.setImages(images != null ? images : Collections.emptyList());
    return dto;
  }

  /**
   * 组装看板分页 DTO：/api/blogs
   */
  public static BlogBoardPageDTO buildBoardPageDTO(int page,
                                                   int size,
                                                   long total,
                                                   List<BlogBoardItemDTO> blogList) {
    BlogBoardPageDTO dto = new BlogBoardPageDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList != null ? blogList : Collections.emptyList());
    return dto;
  }

  /**
   * BlogEntity -> 我的动态列表单条 MyBlogItemDTO
   */
  public static MyBlogItemDTO toMyBlogItemDTO(BlogEntity blog,
                                              int commentCount,
                                              List<String> images) {
    if (blog == null) {
      return null;
    }
    MyBlogItemDTO dto = new MyBlogItemDTO();
    dto.setBlogId(blog.getBlogId());
    dto.setImages(images != null ? images : Collections.emptyList());
    dto.setContent(blog.getContent());
    dto.setCommentCount(commentCount);
    dto.setPublishTime(formatTime(blog.getPublishedTime()));
    return dto;
  }

  /**
   * 组装我的动态分页 DTO：/api/my/blogs
   */
  public static MyBlogPageDTO buildMyBlogPageDTO(int page,
                                                 int size,
                                                 long total,
                                                 List<MyBlogItemDTO> blogList) {
    MyBlogPageDTO dto = new MyBlogPageDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList != null ? blogList : Collections.emptyList());
    return dto;
  }

  /**
   * BlogEntity -> 动态详情 BlogDetailDTO：/api/blogs/{blogId}
   */
  public static BlogDetailDTO toDetailDTO(BlogEntity blog,
                                          AuthorDTO author,
                                          int commentCount,
                                          List<String> images) {
    if (blog == null) {
      return null;
    }
    BlogDetailDTO dto = new BlogDetailDTO();
    dto.setBlogId(blog.getBlogId());
    dto.setContent(blog.getContent());
    dto.setImages(images != null ? images : Collections.emptyList());
    dto.setAuthor(author);
    dto.setCommentCount(commentCount);
    dto.setPublishTime(formatTime(blog.getPublishedTime()));
    return dto;
  }
}
