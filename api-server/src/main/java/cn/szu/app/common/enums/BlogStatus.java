package cn.szu.app.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

import lombok.Getter;

@Getter
public enum BlogStatus {

  // 待发布
  PENDING(0, "待发布"),

  // 已发布
  PUBLISHED(1, "已发布"),

  // 禁用
  DISABLED(2, "禁用"),
  
  DELETED(3, "已删除");
  

  @EnumValue
  @JsonValue
  private final int code;

  private final String desc;

  BlogStatus(int code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
