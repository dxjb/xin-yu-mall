package com.wcw.xinyumall.common.utils;


public class ContextUtil {

    private static final ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    public static void saveUserId(Long userId) {
        threadLocal.set(userId);
    }

    public static Long getUserId() {
        return threadLocal.get();
    }

    public static void remove() {
        threadLocal.remove();
    }
}
