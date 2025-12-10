package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("blog_media")
public class BlogMediaEntity {

  @TableId(type = IdType.AUTO)
  private Long id;

  @TableField("blog_id")
  private Long blogId;

  @TableField("media_id")
  private Long mediaId;

  @TableField("sort_order")
  private int sortOrder;
}
