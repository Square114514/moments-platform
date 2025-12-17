package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import cn.szu.app.common.enums.MediaTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("media")
public class MediaEntity {
  @TableId(type = IdType.AUTO)
  private Long mediaId;

  @TableField("uploader_id")
  private Long uploaderId; // 上传者ID，对应用户ID或管理员ID
  private MediaTypeEnum mediaType; // 1 - 图片, 2 - 视频, 3 - 音频

  @TableField("media_url")
  private String mediaPath;

  @TableField("thumbnail_url")
  private String thumbnailPath;

  private Long fileSize;
  private String fileFormat; // 文件后缀格式, 例如 png
  private Integer width;
  private Integer height;
  private Integer duration; // 视频时长, 单位s

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer isDeleted;
}
