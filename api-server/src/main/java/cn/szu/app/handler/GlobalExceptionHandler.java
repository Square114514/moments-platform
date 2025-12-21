package cn.szu.app.handler;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler  {

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResourceFound(NoResourceFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
      log.warn("BusinessException code={}, msg={}", e.getCode(), e.getMessage(), e);
      return ApiResponse.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException e) {
      log.warn("IllegalArgumentException: {}", e.getMessage(), e);
      return ApiResponse.fail(ErrorCode.PARAM_INVALID);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiResponse<Void> handleMaxSize(MaxUploadSizeExceededException e) {
      log.warn("Upload file too large: {}", e.getMessage(), e);
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), "上传文件超过大小限制");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
      String msg = e.getBindingResult().getFieldError().getDefaultMessage();
      log.warn("Validation failed: {}", msg, e);
      return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), msg);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ApiResponse<Void> handleMissingRequestHeader(MissingRequestHeaderException e) {
        // 构造一个更详细的错误信息
        String msg = String.format("请求头[%s] 缺失", e.getHeaderName());
        log.warn("Missing header: {}", e.getHeaderName(), e);
        return ApiResponse.fail(ErrorCode.PARAM_INVALID.getCode(), msg);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
      log.error("Unhandled exception", e);
      return  ApiResponse.fail(ErrorCode.SERVER_ERROR);
    }

}
