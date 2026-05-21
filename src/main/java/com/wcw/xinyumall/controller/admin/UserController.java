package com.wcw.xinyumall.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.dto.LoginDTO;
import com.wcw.xinyumall.vo.admin.request.LoginReqVO;
import com.wcw.xinyumall.service.UserService;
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
@RestController("adminUserController")
@RequestMapping("/admin/user")
@Tag(name = "后台管理员模块")
public class UserController {

    @Resource
    private UserService userServiceImpl;

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "根据用户名和密码登录")
    public Result<String> login(@RequestBody @Validated LoginReqVO loginReqVO){
        log.info("管理员登录: {}", loginReqVO);
        LoginDTO loginDTO = BeanUtil.copyProperties(loginReqVO, LoginDTO.class);
        String token = userServiceImpl.adminLogin(loginDTO);
        return Result.success(token);
    }
}
