package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("blog_stats")
public class BlogStatsEntity {
  /** 动态ID，主键，自增 */
  @TableId(value = "blog_id", type = IdType.AUTO)
  private Long blogId;

  @TableField("comment_count")
  private int commentCount;

  @TableField("like_count")
  private int likeCount;

}
