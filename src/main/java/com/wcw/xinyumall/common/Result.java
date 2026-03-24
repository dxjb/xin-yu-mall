package com.wcw.xinyumall.common;

import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> success() {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> fail() {
        return new Result<>(ResultCodeEnum.SYSTEM_ERROR.getCode(), ResultCodeEnum.SYSTEM_ERROR.getMessage(), null);
    }

    public static <T> Result<T> fail(String message) {
        if(!StringUtils.hasText(message)){
            message = ResultCodeEnum.SYSTEM_ERROR.getMessage();
        }
        return new Result<>(ResultCodeEnum.SYSTEM_ERROR.getCode(), message, null);
    }

    public static <T> Result<T> fail(Integer code, String message) {
        if(code == null){
            code = ResultCodeEnum.SYSTEM_ERROR.getCode();
        }
        if(!StringUtils.hasText(message)){
            message = ResultCodeEnum.SYSTEM_ERROR.getMessage();
        }
        return new Result<>(code, message, null);
    }
}
