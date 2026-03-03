package cn.szu.app.model.converter.blog;

import cn.szu.app.common.enums.MediaTypeEnum;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.common.utils.UrlGenerator;
import cn.szu.app.config.UploadProperties;
import cn.szu.app.model.dto.blog.*;
import cn.szu.app.model.dto.user.AuthorInfoDTO;
import cn.szu.app.model.entity.BlogEntity;
import cn.szu.app.model.entity.MediaEntity;
import cn.szu.app.model.entity.UserEntity;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Blog 模块转换器：负责 BlogEntity -> 各类 ResponseDTO
 * 只做“拼装返回体”，不做数据库查询、不做业务校验
 */
public class BlogConverter {

  /**
   * BlogEntity -> 看板列表中的单条 BlogBoardResponseDTO.BlogItem
   */
  public static BlogBoardResponseDTO.BlogItem toBoardItemDTO(
    BlogEntity blog,
    AuthorInfoDTO author,
    int commentCount,
    int likeCount,
    boolean isLiked,
    List<String> images
  ) {
    if (blog == null) {
      return null;
    }

    BlogBoardResponseDTO.BlogItem dto = new BlogBoardResponseDTO.BlogItem();
    dto.setBlogId(blog.getBlogId());
    dto.setAuthor(author);
    dto.setContent(blog.getContent());
    dto.setCommentCount(commentCount);
    dto.setLikeCount(likeCount);
    dto.setIsLiked(isLiked);
    dto.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    dto.setImages(images != null ? images : Collections.emptyList());
    return dto;
  }

  /**
   * BlogEntity -> 看板列表V2单条 BlogBoardResponseV2DTO.BlogItem
   */
  public static BlogBoardResponseV2DTO.BlogItem toBoardItemV2DTO(
    BlogEntity blog,
    AuthorInfoDTO author,
    int commentCount,
    int likeCount,
    boolean isLiked,
    List<BlogBoardResponseV2DTO.MediaItem> mediaList
  ) {
    if (blog == null) {
      return null;
    }

    BlogBoardResponseV2DTO.BlogItem dto = new BlogBoardResponseV2DTO.BlogItem();
    dto.setBlogId(blog.getBlogId());
    dto.setAuthor(author);
    dto.setContent(blog.getContent());
    dto.setCommentCount(commentCount);
    dto.setLikeCount(likeCount);
    dto.setIsLiked(isLiked);
    dto.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    dto.setMediaList(mediaList != null ? mediaList : Collections.emptyList());
    return dto;
  }



  /**
   * 组装看板分页 DTO：/api/blogs
   * 字段：blogList/page/size/total（total 用 long）
   */
  public static BlogBoardResponseDTO buildBoardResponseDTO(
    int page,
    int size,
    long total,
    List<BlogBoardResponseDTO.BlogItem> blogList
  ) {
    BlogBoardResponseDTO dto = new BlogBoardResponseDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList != null ? blogList : Collections.emptyList());
    return dto;
  }

  /**
   * 组装看板分页 DTO：/api/v2/blogs
   * 字段：blogList/page/size/total（total 用 long）
   */
  public static BlogBoardResponseV2DTO buildBoardResponseV2DTO(
    int page,
    int size,
    long total,
    List<BlogBoardResponseV2DTO.BlogItem> blogList
  ) {
    BlogBoardResponseV2DTO dto = new BlogBoardResponseV2DTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList != null ? blogList : Collections.emptyList());
    return dto;
  }


  /**
   * BlogEntity -> 我的动态列表单条 MyBlogResponseDTO.BlogItem
   */
  public static MyBlogResponseDTO.BlogItem toMyBlogItemDTO(
    BlogEntity blog,
    int commentCount,
    List<String> images
  ) {
    if (blog == null) {
      return null;
    }

    MyBlogResponseDTO.BlogItem dto = new MyBlogResponseDTO.BlogItem();
    dto.setBlogId(blog.getBlogId());
    dto.setContent(blog.getContent());
    dto.setCommentCount(commentCount);
    dto.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    dto.setImages(images != null ? images : Collections.emptyList());
    return dto;
  }

  /**
   * 组装我的动态分页 DTO：/api/my/blogs
   * （假设字段名也是 blogList/page/size/total 且 total 为 long）
   *
   * ⚠️ 如果你 MyBlogResponseDTO 字段名不同（比如 myBlogList），把 setBlogList 改成你的真实字段即可。
   */
  public static MyBlogResponseDTO buildMyBlogResponseDTO(
    int page,
    int size,
    long total,
    List<MyBlogResponseDTO.BlogItem> blogList
  ) {
    MyBlogResponseDTO dto = new MyBlogResponseDTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList != null ? blogList : Collections.emptyList());
    return dto;
  }



  /**
   * BlogEntity -> 动态详情 BlogDetailResponseDTO：/api/blogs/{blogId}
   */
  public static BlogDetailResponseDTO toDetailDTO(
    BlogEntity blog,
    AuthorInfoDTO author,
    int commentCount,
    int likeCount,
    boolean isLiked,
    List<String> images
  ) {
    if (blog == null) {
      return null;
    }

    BlogDetailResponseDTO dto = new BlogDetailResponseDTO();
    dto.setBlogId(blog.getBlogId());
    dto.setContent(blog.getContent());
    dto.setImages(images != null ? images : Collections.emptyList());
    dto.setAuthor(author);
    dto.setCommentCount(commentCount);
    dto.setLikeCount(likeCount);
    dto.setIsLiked(isLiked);
    dto.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    return dto;
  }

  /** MediaEntity -> DetailV2.MediaItem（生成 url/previewUrl；非 image/video 返回 null） */
  public static BlogDetailResponseV2DTO.MediaItem toDetailV2MediaItem(MediaEntity media, UploadProperties uploadProperties) {
    if (media == null) return null;

    String type = toDetailV2MediaType(media.getMediaType());
    if (type == null) return null; // 过滤非 image/video

    String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
    if (url == null || url.isBlank()) return null;

    BlogDetailResponseV2DTO.MediaItem item = new BlogDetailResponseV2DTO.MediaItem();
    item.setMediaType(type);
    item.setUrl(url);

    item.setWidth(media.getWidth());
    item.setHeight(media.getHeight());
    item.setDuration(media.getDuration());

    String previewUrl = UrlGenerator.makeResourseUrl(media.getPreviewPath(), uploadProperties);
    if (previewUrl != null && !previewUrl.isBlank()) {
      item.setPreviewUrl(previewUrl);
    }
    return item;
  }

  /** 组装 DetailV2 Response */
  public static BlogDetailResponseV2DTO toDetailV2DTO(
    BlogEntity blog,
    AuthorInfoDTO author,
    int commentCount,
    List<BlogDetailResponseV2DTO.MediaItem> mediaList,
    boolean canEdit
  ) {
    if (blog == null) return null;

    BlogDetailResponseV2DTO dto = new BlogDetailResponseV2DTO();
    dto.setBlogId(blog.getBlogId());
    dto.setContent(blog.getContent());
    dto.setAuthor(author);
    dto.setCommentCount(commentCount);

    dto.setIsEdited(toIsEdited(blog.getIsEdited()));
    dto.setCanEdit(canEdit);

    dto.setMediaList(mediaList != null ? mediaList : Collections.emptyList());
    dto.setPublishTime(formatNullable(blog.getPublishTime()));

    // updateTime 为空时可退化为 publishTime（避免前端空值）
    LocalDateTime ut = blog.getUpdateTime() != null ? blog.getUpdateTime() : blog.getPublishTime();
    dto.setUpdateTime(formatNullable(ut));

    return dto;
  }



  /**
   * UserEntity -> AuthorInfoDTO
   * 只做字段映射，不做数据库查询
   */
  public static AuthorInfoDTO toAuthorInfoDTO(UserEntity user) {
    if (user == null) {
      return null;
    }
    AuthorInfoDTO dto = new AuthorInfoDTO();
    dto.setUserId(user.getUserId());
    dto.setNickname(user.getNickname());
    dto.setAvatar(user.getAvatar());
    return dto;
  }

  /**
   * MediaTypeEnum -> 接口字段 mediaType（仅返回 image/video，其它返回 null 表示过滤）
   */
  public static String toBoardV2MediaType(MediaTypeEnum type) {
    if (type == null) return null;
    if (type == MediaTypeEnum.IMAGE) return "image";
    if (type == MediaTypeEnum.VIDEO) return "video";
    return null;
  }

  public static String toDetailV2MediaType(MediaTypeEnum mediaType) {
    if (mediaType == null) return null;
    if (mediaType == MediaTypeEnum.IMAGE) return "image";
    if (mediaType == MediaTypeEnum.VIDEO) return "video";
    return null;
  }

  /** isEdited：兼容 Integer/Boolean 这两种常见存法 */
  public static boolean toIsEdited(Object isEditedVal) {
    if (isEditedVal == null) return false;
    if (isEditedVal instanceof Boolean b) return b;
    if (isEditedVal instanceof Number n) return n.intValue() == 1;
    return "1".equals(String.valueOf(isEditedVal));
  }

  /**
   * canEdit：作者本人 + 24h 内（与你 updatePost 的规则保持一致）
   */
  public static boolean calcCanEdit(BlogEntity blog, Long currUserId) {
    if (blog == null || currUserId == null || currUserId <= 0) return false;
    if (!Objects.equals(blog.getUserId(), currUserId)) return false;

    LocalDateTime baseTime = blog.getPublishTime() != null ? blog.getPublishTime() : blog.getCreateTime();
    if (baseTime == null) return false;

    return !baseTime.plusHours(24).isBefore(LocalDateTime.now());
  }


  public static String formatNullable(LocalDateTime t) {
    return t == null ? null : DateFormatUtils.formatLocalDateTime(t);
  }




  public static MyBlogResponseV2DTO buildMyBlogResponseV2DTO(
    int page, int size, long total, List<MyBlogResponseV2DTO.BlogItem> blogList
  ) {
    MyBlogResponseV2DTO dto = new MyBlogResponseV2DTO();
    dto.setPage(page);
    dto.setSize(size);
    dto.setTotal(total);
    dto.setBlogList(blogList == null ? Collections.emptyList() : blogList);
    return dto;
  }

  public static MyBlogResponseV2DTO.BlogItem toMyBlogItemV2DTO(
    BlogEntity blog,
    int commentCount,
    int likeCount,
    List<MyBlogResponseV2DTO.MediaItem> mediaList
  ) {
    MyBlogResponseV2DTO.BlogItem item = new MyBlogResponseV2DTO.BlogItem();
    item.setBlogId(blog.getBlogId());
    item.setContent(blog.getContent());
    item.setCommentCount(commentCount);
    item.setLikeCount(likeCount);
    item.setPublishTime(DateFormatUtils.formatLocalDateTime(blog.getPublishTime()));
    item.setMediaList(mediaList == null ? Collections.emptyList() : mediaList);
    return item;
  }

  /**
   * MediaEntity -> MyBlogResponseV2DTO.MediaItem
   * 返回 null 表示：不应出现在返回中（如非 image/video、url 为空等）
   */
  public static MyBlogResponseV2DTO.MediaItem toMyBlogV2MediaItem(MediaEntity media, UploadProperties uploadProperties) {
    if (media == null) return null;

    // 只允许 image / video（复用你已有映射）
    String mediaType = toBoardV2MediaType(media.getMediaType());
    if (mediaType == null) return null;

    String url = UrlGenerator.makeResourseUrl(media.getMediaPath(), uploadProperties);
    if (url == null || url.isBlank()) return null;
    MyBlogResponseV2DTO.MediaItem item = new MyBlogResponseV2DTO.MediaItem();
    item.setMediaType(mediaType);
    item.setUrl(url);

    item.setWidth(media.getWidth());
    item.setHeight(media.getHeight());
    item.setDuration(media.getDuration());

    String previewUrl = UrlGenerator.makeResourseUrl(media.getPreviewPath(), uploadProperties);
    if (previewUrl != null && !previewUrl.isBlank()) {
      item.setPreviewUrl(previewUrl);
    }

    return item;
  }

}
