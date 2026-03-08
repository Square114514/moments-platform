package cn.szu.app.model.dto.blog;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

/**
 * 单条动态的详情数据
 */
@Data
public class BlogDetailResponseDTO {

  /** 动态 ID */
  private Long blogId;

  /** 文本内容 */
  private String content;

  /** 图片 URL 列表，空数组表示无图片 */
  private List<String> images;

  /** 作者信息 */
  private AuthorInfoDTO author;

  /** 评论总数 */
  private Integer commentCount;

  /** 点赞总数 */
  private Integer likeCount;

  /** 当前用户是否已点赞 */
  private Boolean isLiked;

  /** 发布时间，字符串即可，前后端约定格式 */
  private String publishTime;
}
