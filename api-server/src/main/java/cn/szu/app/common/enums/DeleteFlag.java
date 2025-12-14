package cn.szu.app.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum DeleteFlag {

  NOT_DELETED(0, "未删除"),
  DELETED(1, "已删除");

  @EnumValue
  @JsonValue
  private final int code;

  private final String desc;

  DeleteFlag(int code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
