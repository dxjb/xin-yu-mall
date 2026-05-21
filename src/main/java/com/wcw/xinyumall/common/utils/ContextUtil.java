package com.wcw.xinyumall.common.utils;


import com.wcw.xinyumall.dto.LoginUserDTO;

public class ContextUtil {

    private static final ThreadLocal<LoginUserDTO> threadLocal = new ThreadLocal<>();

    public static void saveLoginUser(LoginUserDTO loginUser) {
        threadLocal.set(loginUser);
    }

    public static Long getUserId() {
        LoginUserDTO loginUser = threadLocal.get();
        return loginUser == null ? null : loginUser.getUserId();
    }

    public static Integer getRole() {
        LoginUserDTO loginUser = threadLocal.get();
        return loginUser == null ? null : loginUser.getRole();
    }

    public static void remove() {
        threadLocal.remove();
    }
}
