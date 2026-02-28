package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("blog_stats")
public class BlogStatsEntity {

  @TableId(type = IdType.NONE)
  private Long blogId;

  private Integer commentCount;

  private Integer likeCount;
}
