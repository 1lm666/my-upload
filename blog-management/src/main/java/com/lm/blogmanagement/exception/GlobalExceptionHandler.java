package com.lm.blogmanagement.exception;

import com.lm.blogmanagement.pojo.Result;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(1) // 加这个，就不会和 springdoc 冲突！
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        System.out.println("异常信息：" + e.getMessage());
        return Result.error(e.getMessage());
    }
}