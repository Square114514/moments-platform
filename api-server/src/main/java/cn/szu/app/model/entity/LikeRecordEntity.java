package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("like_record")
public class LikeRecordEntity {

  @TableId(type = IdType.NONE)
  private Long blogId;

  private Long userId;

  private LocalDateTime createTime;
}
