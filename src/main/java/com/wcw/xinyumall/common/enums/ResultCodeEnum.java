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
    PRODUCT_SORT_ERROR(2008, "商品排序类型错误"),

    // ===== 分类业务错误 =====
    CATEGORY_NOT_EXIST(3001, "分类不存在"),
    CATEGORY_FATHER_NOT_EXIST(3002, "父分类不存在"),
    CATEGORY_EXIST(3003, "分类已存在"),
    CATEGORY_CHILD_EXIST(3004, "子分类存在"),
    CATEGORY_DISABLE(3005, "分类已禁用"),
    CATEGORY_FATHER_DISABLE(3006, "父分类不可用"),
    CATEGORY_ENABLE(3007, "分类已启用"),
    CATEGORY_CHILD_ENABLE(3008, "子分类已启用"),
    CATEGORY_ADD_FAIL(3009, "分类添加失败"),
    CATEGORY_UPDATE_FAIL(3010, "分类信息修改失败"),
    CATEGORY_DELETE_FAIL(3011, "分类删除失败"),
    CATEGORY_LEVEL_MAX(3012, "分类层级已达最大"),
    CATEGORY_LEVEL_ERROR(3013, "分类层级不符"),
    CATEGORY_HAVE_PRODUCT(3014, "分类下有商品"),
    CATEGORY_PRODUCT_ON_SALE(3015, "分类下有商品在售"),

    // ===== 购物车业务错误 =====
    SHOPPING_CART_NOT_EXIST(4001, "购物车信息不存在"),
    SHOPPING_CART_ADD_FAIL(4002, "购物车添加失败"),
    SHOPPING_CART_COUNT_UPDATE_FAIL(4003, "购物车信息修改失败"),
    SHOPPING_CART_DELETE_FAIL(4004, "购物车信息删除失败"),

    // ===== 收货人业务错误 =====
    RECEIVER_NOT_EXIST(5001, "收货人信息不存在"),
    RECEIVER_ADD_FAIL(5002, "收货人信息添加失败"),
    RECEIVER_UPDATE_FAIL(5003, "收货人信息修改失败"),
    RECEIVER_DELETE_FAIL(5004, "收货人信息删除失败"),
    RECEIVER_SELECTED_FAIL(5005, "设置默认收件信息失败"),

    // ===== 订单业务错误 =====
    SHOPPING_CART_ERROR(6001, "购物车信息异常"),
    PRODUCT_INFORMATION_ERROR(6002,"商品信息异常"),
    ORDER_NOT_EXIST(6003, "订单不存在"),
    ORDER_CREATE_FAIL(6004, "订单创建失败"),
    ORDER_CANNOT_CANCEL(6005, "订单不能取消"),
    PRODUCT_STOCK_NOT_ENOUGH(6006, "商品库存不足"),
    ORDER_CANCEL_FAIL(6007, "订单取消失败"),
    ORDER_CREATE_REPEAT(6008, "请勿重复下单"),
    ORDER_CANCEL_REPEAT(6009, "请勿重复取消"),
    ORDER_NOT_PAID(6010, "订单未支付"),
    ORDER_REFUND_FAIL(6011, "订单退款失败"),

    // ===== 支付业务错误 =====
    PAY_NOT_EXIST(7001, "支付不存在"),
    ORDER_CANNOT_PAY(7002, "订单不能支付"),
    ORDER_PAY_REPEAT(7003, "请勿重复支付"),
    ORDER_PAY_FAIL(7004, "订单支付失败"),
    PAY_SIGN_ERROR(7005, "签名错误"),
    PAY_AMOUNT_ERROR(7006, "支付金额错误"),
    ORDER_EXPIRED(7007, "订单已过期"),

    // ===== 智能业务错误 =====
    CHAT_SESSION_ADD_FAIL(8001, "会话添加失败"),
    CHAT_SESSION_NOT_EXIST(8002, "会话不存在"),
    CHAT_SESSION_DELETED(8003, "会话已删除"),
    CHAT_SESSION_DELETE_FAIL(8004, "会话删除失败"),
    CHAT_SESSION_UPDATE_FAIL(8005, "会话标题修改失败"),
    CHAT_ERROR(8006, "对话出现异常"),


    // ===== 系统错误 =====
    SERVER_BUSY(500, "服务器繁忙，请稍后再试");

    private final Integer code;
    private final String message;
}