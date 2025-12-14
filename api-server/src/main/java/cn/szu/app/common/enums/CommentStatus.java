package cn.szu.app.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CommentStatus {

  ENABLED(1, "启用"),
  DISABLED(0, "禁用");

  @EnumValue
  @JsonValue
  private final int code;

  private final String desc;

  CommentStatus(int code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
