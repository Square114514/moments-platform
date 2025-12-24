package cn.szu.app.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("user")
public class UserEntity {
    @TableId(type = IdType.AUTO)
    private Long userId;
    private String account;
    private String nickname;
    private String passwordHash;
    private String phoneNumber;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String bio;
    @TableField("user_state")
    private Integer userState;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registrationDate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer isDeleted;
}
