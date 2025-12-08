package cn.szu.app.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class UserEntity {
    @TableId(type = IdType.AUTO)
    private Long userId;
    private String account;
    private String nickName;
    private String passwordHash;
    private String phoneNumber;
    private String avatar;
    private Integer userState;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registrationDate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    @TableLogic
    private Integer isDeleted;
}