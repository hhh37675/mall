package com.hhh.mall.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace(); // 打印报错堆栈方便调试
        return Result.error(e.getMessage() != null ? e.getMessage() : "服务器未知错误");
    }
}