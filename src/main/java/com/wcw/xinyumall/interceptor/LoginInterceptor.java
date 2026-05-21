package com.wcw.xinyumall.interceptor;

import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.dto.LoginUserDTO;
import com.wcw.xinyumall.entity.UserDO;
import com.wcw.xinyumall.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private UserService userServiceImpl;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        String token = request.getHeader("Authorization");

        if (!StringUtils.hasText(token)) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }

        token = removeBearerPrefix(token);
        LoginUserDTO loginUser = jwtUtil.parseToken(token);

        if (loginUser.getUserId() == null || loginUser.getUserId() <= 0) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }
        UserDO user = userServiceImpl.lambdaQuery()
                .eq(UserDO::getId, loginUser.getUserId())
                .one();
        if (user == null || user.getDeleted() == 1 || user.getStatus() == null || user.getStatus() == 0) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }
        Integer userRole = user.getRole() == null ? 0 : user.getRole();
        if (!userRole.equals(loginUser.getRole())) {
            response.setStatus(ResultCodeEnum.UNAUTHORIZED.getCode());
            return false;
        }
        if (request.getRequestURI().startsWith("/admin/") && userRole != 1) {
            response.setStatus(ResultCodeEnum.FORBIDDEN.getCode());
            return false;
        }
        ContextUtil.saveLoginUser(new LoginUserDTO(user.getId(), userRole));
        return true;
    }

    private String removeBearerPrefix(String token) {
        if (token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        ContextUtil.remove();
    }
}
