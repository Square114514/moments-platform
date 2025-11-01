package cn.szu.app.model.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
// TODO: 当前表名为示例占位，建表后与实际表名对齐
@TableName("example")
public class AppUserEntity {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String nickname;
  private String avatarUrl;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  // TODO: 如启用逻辑删除，可在本字段上添加 @TableLogic 注解
  // 约定：0=未删除，1=已删除；并在建表时设置默认值
  private Integer deleted;

  @Version
  // TODO: 已添加乐观锁版本号字段，配合 MyBatis-Plus OptimisticLockerInnerInterceptor 使用
  private Long version;
}
