package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_stats")
public class UserStatsEntity {
  /** 动态ID，主键，自增 */
  @TableId(value = "user_id", type = IdType.AUTO)
  private Long userId;

  @TableField("blog_count")
  private int blogCount;

  @TableField("like_count")
  private int likeCount;

  @TableField("follow_count")
  private int followCount;

  @TableField("fans_count")
  private int fansCount;

}
