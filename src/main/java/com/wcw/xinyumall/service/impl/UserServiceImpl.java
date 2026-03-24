package com.wcw.xinyumall.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.constants.RedisConstsant;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.pojo.UserDO;
import com.wcw.xinyumall.mapper.UserMapper;
import com.wcw.xinyumall.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private JwtUtil jwtUtil;

    /**
     * 生成验证码
     * @param phone
     * @return
     */
    @Override
    public String checkCode(String  phone){
        //简单生成验证码,后面完善获取验证码业务
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        String checkCode = String.valueOf(code);
        redisUtil.set(RedisConstsant.USER_LOGIN_CODE + phone, checkCode, RedisConstsant.USER_LOGIN_CODE_TIME, RedisConstsant.USER_LOGIN_CODE_TIME_UNIT);
        return checkCode;
    }

    /**
     * 用户注册
     * @param phone
     * @param password
     * @param code
     * @return
     */
    @Override
    public void register(String phone, String password, String code){
        String checkCode = (String) redisUtil.get(RedisConstsant.USER_LOGIN_CODE + phone);
        if (!code.equals(checkCode)){
            throw new BusinessException(ResultCodeEnum.CHECK_CODE_ERROR);
        }
        redisUtil.delete(RedisConstsant.USER_LOGIN_CODE + phone);
        LambdaQueryWrapper<UserDO> userDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userDOLambdaQueryWrapper.eq(UserDO::getPhone, phone);
        UserDO user = this.getOne(userDOLambdaQueryWrapper);
        if (user != null){
            throw new BusinessException(ResultCodeEnum.USER_EXIST);
        }
        //加密密码
        String encodePassword = BCrypt.hashpw(password);
        UserDO userDO = new UserDO();
        userDO.setPhone(phone);
        userDO.setPassword(encodePassword);
        userDO.setUsername(phone);
        //生成随机默认昵称
        userDO.setNickName(UUID.randomUUID().toString().replace("-", "").substring(0,8));
        this.save(userDO);
    }

    /**
     * 用户登录
     * @param username
     * @param password
     * @return
     */
    @Override
    public String login(String username, String password){
        LambdaQueryWrapper<UserDO> userDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userDOLambdaQueryWrapper.eq(UserDO::getUsername, username);
        UserDO user = this.getOne(userDOLambdaQueryWrapper);
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if (BCrypt.checkpw(user.getPassword(),password)){
            throw new BusinessException(ResultCodeEnum.USER_OR_PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(user.getId());
        log.info("用户{}登录成功,生成token: {}",user.getUsername(), token);
        return token;
    }
}
