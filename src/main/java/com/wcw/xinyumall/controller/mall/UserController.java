package com.wcw.xinyumall.controller.mall;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.common.utils.UserUtil;
import com.wcw.xinyumall.entity.dto.user.*;
import com.wcw.xinyumall.entity.vo.MyInfoVO;
import com.wcw.xinyumall.entity.vo.UserInfoVO;
import com.wcw.xinyumall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/mall/user")
@Tag(name = "用户接口")
@Validated
public class UserController {

    @Resource
    private UserService userServiceImpl;

    @PostMapping("/login/checkCode")
    @Operation(summary = "生成验证码", description = "根据手机号生成验证码")
    public Result<String> loginCheckCode(@RequestBody @Validated CheckCodeDTO checkCodeDTO){
        String phone = checkCodeDTO.getPhone();
        UserUtil.checkPhone(phone);
        log.info("生成验证码: {}", checkCodeDTO);
        String checkCode = userServiceImpl.loginCheckCode(phone);
        return Result.success(checkCode);
    }

    @PostMapping("/login/register")
    @Operation(summary = "用户注册", description = "根据手机号和密码以及验证码注册")
    public Result register(@RequestBody @Validated RegisterDTO registerDTO){
        String phone = registerDTO.getPhone();
        String code = registerDTO.getCheckCode();
        String password = registerDTO.getPassword();
        UserUtil.checkPhone(phone);
        UserUtil.checkPassword(password);
        UserUtil.checkCode(code);
        log.info("用户注册: {}", registerDTO);
        userServiceImpl.register(phone, password, code);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码登录")
    public Result<String> login(@RequestBody @Validated LoginDTO loginDTO){
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        UserUtil.checkPhone(username);
        UserUtil.checkPassword(password);
        String token = userServiceImpl.login(username, password);
        return Result.success(token);
    }

    @PutMapping("/me/update")
    @Operation(summary = "更改用户信息", description = "更改用户信息")
    public Result updateUser(@RequestBody @Validated UpdateDTO updateDTO){
        log.info("更新用户信息: {}", updateDTO);
        String image = updateDTO.getImage();
        String nickName = updateDTO.getNickName();
        Integer gender = updateDTO.getGender();
        UserUtil.checkNickName(nickName);
        if(gender!=null){
            UserUtil.checkGender(gender);
        }
        userServiceImpl.updateUser(nickName,image,gender,ContextUtil.getUserId());
        return Result.success();
    }

    @PostMapping("/me/updatePassword/checkCode")
    @Operation(summary = "生成验证码", description = "根据手机号生成验证码")
    public Result<String> updatePasswordCheckCode(@RequestBody @Validated CheckCodeDTO checkCodeDTO){
        String phone = checkCodeDTO.getPhone();
        UserUtil.checkPhone(phone);
        log.info("生成验证码: {}", checkCodeDTO);
        String checkCode = userServiceImpl.updatePasswordCheckCode(phone,ContextUtil.getUserId());
        return Result.success(checkCode);
    }



    @PutMapping("/me/updatePassword")
    @Operation(summary = "更改用户密码", description = "更改用户密码")
    public Result updatePassword(@RequestBody @Validated UpdatePasswordDTO updatePasswordDTO){
        log.info("更新用户密码: {}", updatePasswordDTO);
        String newPassword = updatePasswordDTO.getNewPassword();
        String phone = updatePasswordDTO.getPhone();
        String code = updatePasswordDTO.getCheckCode();
        UserUtil.checkPassword(newPassword);
        UserUtil.checkPhone(phone);
        UserUtil.checkCode(code);
        userServiceImpl.updatePassword(phone,code,newPassword,ContextUtil.getUserId());
        return Result.success();
    }

    @DeleteMapping("/me/delete")
    @Operation(summary = "注销用户", description = "注销用户")
    public Result deleteUser(){
        log.info("注销用户");
        userServiceImpl.deleteUser(ContextUtil.getUserId());
        return Result.success();
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前用户信息")
        public Result<MyInfoVO> getMyInfo(){
        log.info("获取当前用户信息");
        Long userId = ContextUtil.getUserId();
        MyInfoVO myInfo = userServiceImpl.getMyInfo(userId);
        return Result.success(myInfo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户信息", description = "获取用户信息")
    public Result<UserInfoVO> getUserInfo(@PathVariable("id")@NotNull Long userId){
        log.info("获取用户信息: {}", userId);
        if (userId<=0){
            new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        UserInfoVO userInfo = userServiceImpl.getUserInfo(userId);
        return Result.success(userInfo);
    }

}
