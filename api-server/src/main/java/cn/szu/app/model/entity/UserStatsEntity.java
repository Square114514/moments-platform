package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_stats")
public class UserStatsEntity {
  /** 用户ID，主键 */
  @TableId(value = "user_id", type = IdType.NONE)
  private Long userId;

  @TableField("blog_count")
  private Integer blogCount;

  @TableField("like_received_count")
  private Integer likeReceivedCount;

  @TableField("following_count")
  private Integer followingCount;

  @TableField("fans_count")
  private Integer fansCount;
}
