package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("follow")
public class FollowEntity {
  @TableField("follower_id")
  private Long followerId;

  @TableField("following_id")
  private Long followingId;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;
}
