package com.wcw.xinyumall.controller.admin;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.entity.vo.admin.request.LoginReqVO;
import com.wcw.xinyumall.service.admin.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController("adminAuthController")
@RequestMapping("/admin/auth")
@Tag(name = "后台管理员模块")
public class AuthController {

    @Resource
    private AuthService adminAuthService;

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "根据用户名和密码登录")
    public Result<String> login(@RequestBody @Validated LoginReqVO loginReqVO){
        String token = adminAuthService.login(loginReqVO);
        return Result.success(token);
    }
}
