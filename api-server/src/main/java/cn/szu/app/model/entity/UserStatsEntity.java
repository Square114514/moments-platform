package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_stats")
public class UserStatsEntity {

  @TableId(type = IdType.NONE)
  private Long userId;

  private Integer blogCount;

  private Integer likeReceivedCount;

  private Integer followingCount;

  private Integer fansCount;
}
