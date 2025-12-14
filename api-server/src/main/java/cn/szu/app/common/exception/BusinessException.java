package cn.szu.app.common.exception;

import cn.szu.app.common.enums.ErrorCode;

/**
 * 业务异常类
 *
 * <p>出现业务逻辑错误时，通常使用此类抛出异常。</p>
 */
public class BusinessException extends RuntimeException {

  private final int code;

  public BusinessException(ErrorCode errorCode) {
    super(errorCode.getMsg());
    this.code = errorCode.getCode();
  }

  public BusinessException(ErrorCode errorCode, String detailMessage) {
    super(detailMessage);
    this.code = errorCode.getCode();
  }

  public BusinessException(int code, String message) {
    super(message);
    this.code = code;
  }

  public int getCode() {
    return code;
  }
}
