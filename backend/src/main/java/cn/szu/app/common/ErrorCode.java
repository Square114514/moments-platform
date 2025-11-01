package cn.szu.app.common;

import lombok.Getter;

@Getter
public enum ErrorCode {
  OK(0, "OK"),
  BAD_REQUEST(400, "参数错误"),
  UNAUTHORIZED(401, "未登录或已过期"),
  FORBIDDEN(403, "没有权限"),
  NOT_FOUND(404, "资源不存在"),
  SERVER_ERROR(500, "服务器开小差"),

  // 业务类
  USER_NOT_FOUND(1001, "用户不存在"),
  USER_DISABLED(1002, "用户已禁用"),
  DUPLICATE_NICKNAME(1003, "昵称已存在");

  private final int code;
  private final String msg;
  ErrorCode(int code, String msg) { this.code = code; this.msg = msg; }
}
