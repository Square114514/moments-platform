package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对应 comment 表（评论表）
 */
@Data
@TableName("comment")
public class CommentEntity {

  /** 评论ID，自增主键 */
  @TableId(value = "comment_id", type = IdType.AUTO)
  private Long commentId;

  /** 所属动态ID，非空 */
  @TableField("blog_id")
  private Long blogId;

  /** 评论用户ID，非空 */
  @TableField("user_id")
  private Long userId;

  /** 状态：1-启用，0-禁用，默认1 */
  @TableField("status")
  private Integer status;

  /** 根评论ID，可空（一级评论为自身或null） */
  @TableField("root_comment_id")
  private Long rootCommentId;

  /** 父评论ID，可空 */
  @TableField("parent_comment_id")
  private Long parentCommentId;

  /** 评论内容，非空，VARCHAR(1000) */
  @TableField("content")
  private String content;

  /** 被回复的用户ID，可空 */
  @TableField("reply_to_user_id")
  private Long replyToUserId;

  /** 评论时间，默认CURRENT_TIMESTAMP */
  @TableField("comment_time")
  private LocalDateTime commentTime;

  /** 修改时间，自动更新 */
  @TableField("update_time")
  private LocalDateTime updateTime;

  /** 软删除标记，0-未删除，1-已删除 */
  @TableField("is_deleted")
  @TableLogic
  private Integer isDeleted;
}
