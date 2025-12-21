package cn.szu.app.common.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {

  OK(0, "OK"),

  // 通用/认证
  PARAM_INVALID(1001, "参数不合法"),
  UNAUTHORIZED(1002, "未登录或登录已过期（token 无效 / 未提供）"),

  // 账号与注册登录
  //登录
  ACCOUNT_PASSWORD_ERROR(1003, "账号或密码错误"),
  ACCOUNT_DISABLED(1004, "账号已被禁用"),
  ACCOUNT_NOT_FOUND(1005, "账号不存在"),

  // 注册
  ACCOUNT_EXISTS(1006, "账号已存在"),
  PHONE_EXISTS(1007, "手机号已被绑定"),

  // 动态相关
  BLOG_EDIT_EXPIRED(1101, "动态已超过可编辑时间"),

  SERVER_ERROR(1500, "Internal Server Error");

  private final int code;
  private final String msg;

  ErrorCode(int code, String msg) {
    this.code = code;
    this.msg = msg;
  }
}
