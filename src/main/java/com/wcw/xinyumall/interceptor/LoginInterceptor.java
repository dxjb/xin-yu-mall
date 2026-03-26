package com.wcw.xinyumall.interceptor;

import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.properties.JwtProperties;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Resource
    private JwtProperties jwtProperties;
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        String token = request.getHeader("Authorization");

        if (!StringUtils.hasText(token)) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }

        Long userId = jwtUtil.parseToken(token);

        if (userId == null || userId <= 0) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }
        ContextUtil.saveUserId(userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        ContextUtil.remove();
    }
}