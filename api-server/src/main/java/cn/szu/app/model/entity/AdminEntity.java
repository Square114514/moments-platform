package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin")
public class AdminEntity {
  /**
   * 等数据库确定与数据库同步
   */
  @TableId(type = IdType.AUTO)
  private Long adminId;

  @TableField("account")
  private String account;

  @TableField("passwordHash")
  private String passwordHash;

  @TableField("role")
  private Integer role;

  @TableField("status")
  private Integer status;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createdTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updatedTime;

  @TableLogic
  private Integer isDeleted;

}
