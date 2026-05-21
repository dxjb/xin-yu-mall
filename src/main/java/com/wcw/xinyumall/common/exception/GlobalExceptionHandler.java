package com.wcw.xinyumall.common.exception;

import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidException(MethodArgumentNotValidException e) {

        FieldError error = e.getBindingResult().getFieldError();

        return Result.fail(ResultCodeEnum.PARAM_ERROR.getCode(),error.getDefaultMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result handleConstraintException(ConstraintViolationException e) {

        // 拿到第一个错误
        ConstraintViolation<?> violation = e.getConstraintViolations().iterator().next();

        return Result.fail(ResultCodeEnum.PARAM_ERROR.getCode(),violation.getMessage());
    }

    /**
     * 其他未知异常（兜底）
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        e.printStackTrace(); // 开发阶段建议打印
        return Result.fail();
    }
}