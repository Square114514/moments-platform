package cn.szu.app.common;

import cn.szu.app.common.enums.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
  /** 0=成功；非0=失败（业务/系统错误） */
  private Integer code;
  /** 人类可读消息；成功默认 "OK" */
  private String msg;
  /** 业务数据载体；失败通常为 null，也可放错误详情 */
  private T data;

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(0, "OK", data);
  }

  public static <T> ApiResponse<T> ok() {
    return new ApiResponse<>(0, "OK", null);
  }

  public static <T> ApiResponse<T> fail(ErrorCode errorCode) {
    return new ApiResponse<>(errorCode.getCode(), errorCode.getMsg(), null);
  }

  public static <T> ApiResponse<T> fail(int code, String msg) {
    return new ApiResponse<>(code, msg, null);
  }

  public static <T> ApiResponse<T> fail(int code, String msg, T data) {
    return new ApiResponse<>(code, msg, data);
  }
}
