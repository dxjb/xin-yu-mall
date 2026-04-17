package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.entity.vo.app.request.*;
import com.wcw.xinyumall.entity.vo.app.response.MyInfoRespVO;
import com.wcw.xinyumall.entity.vo.app.response.UserInfoRespVO;
import com.wcw.xinyumall.service.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("appUserController")
@Slf4j
@RequestMapping("/app/user")
@Tag(name = "用户端用户模块")
@Validated
public class UserController {

    @Resource
    private UserService appUserService;

    @PostMapping("/login/checkCode")
    @Operation(summary = "生成验证码", description = "根据手机号生成验证码")
    public Result<String> loginCheckCode(@RequestBody @Validated CheckCodeReqVO checkCodeReqVO){
        log.info("生成验证码: {}", checkCodeReqVO);
        String checkCode = appUserService.loginCheckCode(checkCodeReqVO);
        return Result.success(checkCode);
    }

    @PostMapping("/login/register")
    @Operation(summary = "用户注册", description = "根据手机号和密码以及验证码注册")
    public Result register(@RequestBody @Validated RegisterReqVO registerReqVO){
        log.info("用户注册: {}", registerReqVO);
        appUserService.register(registerReqVO);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码登录")
    public Result<String> login(@RequestBody @Validated LoginReqVO loginReqVO){
        log.info("用户登录: {}", loginReqVO);
        String token = appUserService.login(loginReqVO);
        return Result.success(token);
    }

    @PutMapping("/me/update")
    @Operation(summary = "更改用户信息", description = "更改用户信息")
    public Result updateUser(@RequestBody @Validated UserUpdateReqVO userUpdateReqVO){
        log.info("更新用户信息: {}", userUpdateReqVO);
        appUserService.updateUser(userUpdateReqVO,ContextUtil.getUserId());
        return Result.success();
    }

    @PostMapping("/me/updatePassword/checkCode")
    @Operation(summary = "生成验证码", description = "根据手机号生成验证码")
    public Result<String> updatePasswordCheckCode(@RequestBody @Validated CheckCodeReqVO checkCodeReqVO){
        log.info("生成验证码: {}", checkCodeReqVO);
        String checkCode = appUserService.updatePasswordCheckCode(checkCodeReqVO,ContextUtil.getUserId());
        return Result.success(checkCode);
    }



    @PutMapping("/me/updatePassword")
    @Operation(summary = "更改用户密码", description = "更改用户密码")
    public Result updatePassword(@RequestBody @Validated PasswordUpdateReqVO passwordUpdateReqVO){
        log.info("更新用户密码: {}", passwordUpdateReqVO);
        appUserService.updatePassword(passwordUpdateReqVO,ContextUtil.getUserId());
        return Result.success();
    }

    @DeleteMapping("/me/delete")
    @Operation(summary = "注销用户", description = "注销用户")
    public Result deleteUser(){
        log.info("注销用户");
        appUserService.deleteUser(ContextUtil.getUserId());
        return Result.success();
    }

    @GetMapping("/me/detail")
    @Operation(summary = "获取当前用户信息", description = "获取当前用户信息")
        public Result<MyInfoRespVO> getMyInfo(){
        log.info("获取当前用户信息");
        MyInfoRespVO myInfo = appUserService.getMyInfo(ContextUtil.getUserId());
        return Result.success(myInfo);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取用户信息", description = "获取用户信息")
    public Result<UserInfoRespVO> getUserInfo(@PathVariable("id")@Min(value = 1L,message = "用户ID不能小于1") @NotNull(message = "用户ID不能为空") Long userId){
        log.info("获取用户信息: {}", userId);
        UserInfoRespVO userInfo = appUserService.getUserInfo(userId);
        return Result.success(userInfo);
    }

}
