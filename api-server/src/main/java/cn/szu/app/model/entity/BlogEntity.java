package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对应 blog 表（动态表）
 */
@Data
@TableName("blog")
public class BlogEntity {

  /** 动态ID，主键，自增 */
  @TableId(value = "blog_id", type = IdType.AUTO)
  private Long blogId;

  /** 发布用户ID，非空 */
  @TableField("user_id")
  private Long userId;

  /** 文本内容，非空 */
  @TableField("content")
  private String content;

  /** 状态：0-待发布，1-已发布，2-禁用；默认 1 */
  @TableField("status")
  private Integer status;

  /** 创建时间，默认 CURRENT_TIMESTAMP */
  @TableField("created_time")
  private LocalDateTime createdTime;

  /** 发布时间，默认 CURRENT_TIMESTAMP */
  @TableField("published_time")
  private LocalDateTime publishedTime;

  /** 更新时间，自动更新 */
  @TableField("updated_time")
  private LocalDateTime updatedTime;

  /** 软删除标记，0-未删除，1-已删除 */
  @TableField("is_deleted")
  private Boolean isDeleted;
}
