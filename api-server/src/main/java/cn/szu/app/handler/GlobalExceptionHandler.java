package cn.szu.app.handler;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler  {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
      return ApiResponse.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException e) {
      return ApiResponse.fail(ErrorCode.PARAM_INVALID);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
      log.error("Unhandled exception", e);
      return  ApiResponse.fail(ErrorCode.SERVER_ERROR);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiResponse<Void> handleMaxSize(MaxUploadSizeExceededException e) {
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), "上传文件超过大小限制");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
      String msg = e.getBindingResult().getFieldError().getDefaultMessage();
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), msg);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ApiResponse<Void> handleMissingRequestHeader(MissingRequestHeaderException e) {
        // 构造一个更详细的错误信息
        String msg = String.format("请求头 [%s] 缺失", e.getHeaderName());
        return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), msg);
    }

}
