package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("media")
public class MediaEntity {

  @TableId(type = IdType.AUTO)
  private Long mediaId;

  @TableField("uploader_id")
  private Long uploaderId;

  @TableField("media_type")
  private int mediaType;

  @TableField("media_url")
  private String mediaUrl;

  @TableField("thumbnail_url")
  private String thumbnailUrl;

  @TableField("file_size")
  private int fileSize;

  @TableField("file_format")
  private String fileFormat;

  private int width;
  private int height;
  private int duration;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer isDeleted;
}
