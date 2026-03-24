package com.wcw.xinyumall.controller.mall;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.entity.dto.user.CheckCodeRequest;
import com.wcw.xinyumall.entity.dto.user.LoginRequest;
import com.wcw.xinyumall.entity.dto.user.RegisterRequest;
import com.wcw.xinyumall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/mall/user")
@Tag(name = "用户接口")
public class UserController {

    @Resource
    private UserService userServiceImpl;

    @PostMapping("/checkCode")
    @Operation(summary = "生成验证码", description = "根据手机号生成验证码")
    public Result checkCode(@RequestBody @Valid CheckCodeRequest checkCodeRequest){
        String phone = checkCodeRequest.getPhone();
        //判断手机号是否合法
        if (!phone.matches("^1[3-9]{2}\\d{8}$")){
            return Result.fail(ResultCodeEnum.PHONE_FORMAT_ERROR.getCode(),ResultCodeEnum.PHONE_FORMAT_ERROR.getMessage());
        }
        log.info("生成验证码: {}", checkCodeRequest);
        String checkCode = userServiceImpl.checkCode(phone);
        return Result.success(checkCode);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "根据手机号和密码以及验证码注册")
    @Transactional
    public Result register(@RequestBody @Valid RegisterRequest registerRequest){
        String phone = registerRequest.getPhone();
        String code = registerRequest.getCheckCode();
        String password = registerRequest.getPassword();
        if (!phone.matches("^1[3-9]{2}\\d{8}$")){
            return Result.fail(ResultCodeEnum.PHONE_FORMAT_ERROR.getCode(), ResultCodeEnum.PHONE_FORMAT_ERROR.getMessage());
        }
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$")) {
            return Result.fail(ResultCodeEnum.PASSWORD_FORMAT_ERROR.getCode(), ResultCodeEnum.PASSWORD_FORMAT_ERROR.getMessage());
        }
        if (!code.matches("^\\d{6}$")){
            return Result.fail(ResultCodeEnum.CHECK_CODE_FORMAT_ERROR.getCode(), ResultCodeEnum.CHECK_CODE_ERROR.getMessage());
        }
        log.info("用户注册: {}", registerRequest);
        userServiceImpl.register(phone, password, code);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码登录")
    public Result<String> login(@RequestBody @Valid LoginRequest loginRequest){
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        String token = userServiceImpl.login(username, password);
        return Result.success(token);
    }
}
