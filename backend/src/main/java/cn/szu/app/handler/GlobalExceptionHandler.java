package cn.szu.app.handler;

import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler  {

    // TODO: 添加对应注解
    public String handleException(Exception e) {
        // TODO: 捕获所有异常，统一返回: e.getClass().getSimpleName() + " - " + e.getMessage();
        return null;
    }
}
