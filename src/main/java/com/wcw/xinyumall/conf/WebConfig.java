package com.wcw.xinyumall.conf;
import com.wcw.xinyumall.interceptor.LoginInterceptor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/app/**","/admin/**")
                .excludePathPatterns("/app/user/login",
                        "/app/user/login/register",
                        "/app/user/login/checkCode",
                        "/admin/user/login",
                        "/app/payOrder/callback");

    }
}