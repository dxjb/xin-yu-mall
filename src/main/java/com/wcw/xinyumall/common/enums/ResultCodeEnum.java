package com.wcw.xinyumall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    // ===== 成功 =====
    SUCCESS(200, "成功"),

    // ===== 客户端错误 =====
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),

    // ===== 业务错误（自定义）=====
    PHONE_FORMAT_ERROR(1001, "手机号格式错误"),
    PASSWORD_FORMAT_ERROR(1002, "密码格式错误"),
    CHECK_CODE_FORMAT_ERROR(1003, "验证码格式错误"),
    CHECK_CODE_ERROR(1004, "验证码错误"),
    USER_EXIST(1005, "用户已存在"),
    USER_NOT_EXIST(1006, "用户不存在"),
    USER_OR_PASSWORD_ERROR(1007, "用户名或密码错误"),
    USER_LOGIN_EXPIR(1008, "用户登录过期"),

    // ===== 系统错误 =====
    SYSTEM_ERROR(500, "系统错误");

    private final Integer code;
    private final String message;
}