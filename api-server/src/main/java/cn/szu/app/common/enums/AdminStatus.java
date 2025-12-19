package cn.szu.app.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum AdminStatus {

  // 禁用
  DISABLED(0, "禁用"),

  // 启用
  ENABLED(1, "启用");

  @EnumValue
  @JsonValue
  private final int code;

  private final String desc;

  AdminStatus(int code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
