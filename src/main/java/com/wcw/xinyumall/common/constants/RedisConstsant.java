package com.wcw.xinyumall.common.constants;

import java.util.concurrent.TimeUnit;

public class RedisConstsant {
    // 用户登录验证码
    public static final String USER_LOGIN_CODE = "user:login:code:";
    //验证码持续时间
    public static final long USER_LOGIN_CODE_TIME = 5;
    //验证码时间单位
    public static final TimeUnit USER_LOGIN_CODE_TIME_UNIT = TimeUnit.MINUTES;
}
