package com.gdou.common;


import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
    全局异常处理 自定义业务异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e){
        // 业务异常只记 warn，便于排查但不污染 error 日志
        log.warn("业务异常：code={}, msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }
    /** 其他未知异常 */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        // 第二个参数传入 e，Slf4j 会打印完整堆栈（不要写成 e.getMessage()，那样会丢堆栈）
        log.error("系统异常", e);
        return Result.error(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMessage());
    }
    }


