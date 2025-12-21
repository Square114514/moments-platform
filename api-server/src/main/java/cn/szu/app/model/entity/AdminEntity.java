package cn.szu.app.model.entity;

import cn.szu.app.common.enums.AdminStatus;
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

  @TableField("password_hash")
  private String passwordHash;

  @TableField("role")
  private Integer role;

  @TableField("status")
  private AdminStatus status;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer isDeleted;

}
