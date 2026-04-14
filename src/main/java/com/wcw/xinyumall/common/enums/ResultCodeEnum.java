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

    // ===== 用户业务错误 =====
    CHECK_CODE_ERROR(1001, "验证码错误"),
    USER_EXIST(1002, "用户已存在"),
    USER_NOT_EXIST(1003, "用户不存在"),
    USER_OR_PASSWORD_ERROR(1004, "用户名或密码错误"),
    USER_LOGIN_EXPIR(1005, "用户登录过期"),
    USER_NICK_NAME_EXIST(1006, "昵称已存在"),
    USER_PHONE_ERROR(1007, "手机号错误"),
    USER_REGISTER_FAIL(1008,"用户注册失败"),
    USER_UPDATE_FAIL(1009, "用户信息修改失败"),
    USER_DELETE_FAIL(1010, "用户注销失败"),

    // ===== 商品业务错误 =====
    PRODUCT_NOT_EXIST(2001, "商品不存在"),
    PRODUCT_EXIST(2002, "商品已存在"),
    PRODUCT_ON_SALE(2003, "商品已上架"),
    PRODUCT_OFF_SALE(2004, "商品已下架"),
    PRODUCT_DELETE_FAIL(2005, "商品删除失败"),
    PRODUCT_UPDATE_FAIL(2006, "商品信息修改失败"),
    PRODUCT_ADD_FAIL(2007, "商品添加失败"),
    PRODUCT_NOT_ON_SALE(2008, "商品未上架"),
    PRODUCT_SORT_ERROR(2009, "商品排序类型错误"),

    // ===== 系统错误 =====
    SYSTEM_ERROR(500, "系统错误");

    private final Integer code;
    private final String message;
}