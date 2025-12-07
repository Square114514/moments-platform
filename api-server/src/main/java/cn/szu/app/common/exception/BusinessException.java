package cn.szu.app.common.exception;

import cn.szu.app.common.ErrorCode;

/**
 * 业务异常类
 *
 * <p>出现业务逻辑错误, 通常使用此类抛出异常</p>
 */
public class BusinessException extends RuntimeException {

  private final int code;
  private final String message;

  public BusinessException(ErrorCode errorCode) {
    this.code = errorCode.getCode();
    this.message = errorCode.getMsg();
  }

  public BusinessException(int code, String message) {
    super(message);
    this.code = code;
    this.message = message;
  }

  public int getCode() {
    return code;
  }

  @Override
  public String getMessage() {
    return message;
  }
}
