package cn.szu.app.model.dto.comment;

import cn.szu.app.model.dto.user.AuthorInfoDTO;
import lombok.Data;

import java.util.List;

@Data
public class CommentPageResponseDTO {
  /** 顶层评论列表（分页） */
  private List<CommentItem> commentList;
  private Integer page;
  private Integer size;
  private Long total;

  @Data
  public static class CommentItem {
    private Long commentId;
    /** 根评论ID，顶层 = 自身 */
    private Long rootId;
    /** 父评论ID，顶层为0 */
    private Long parentId;
    private AuthorInfoDTO author;
    /** 被回复的用户ID（顶层为0或null） */
    private Long replyToUserId;
    private AuthorInfoDTO replyToAuthor;
    private String content;
    private String commentTime;
    /** 该根评论下的子回复总数 */
    private Integer replyCount;
    /** 子回复预览列表 */
    private List<ReplyItem> replies;
  }

  @Data
  public static class ReplyItem {
    private Long commentId;
    private Long rootId;
    private Long parentId;
    private AuthorInfoDTO author;
    /** 被回复的用户ID */
    private Long replyToUserId;
    private AuthorInfoDTO replyToAuthor;
    private String content;
    private String commentTime;
  }
}
