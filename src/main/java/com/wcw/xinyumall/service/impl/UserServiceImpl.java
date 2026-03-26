package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.constants.RedisConstsant;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.pojo.UserDO;
import com.wcw.xinyumall.entity.vo.MyInfoVO;
import com.wcw.xinyumall.entity.vo.UserInfoVO;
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


    //TODO:待完善
    /**
     * 生成验证码
     * @param phone
     * @return
     */
    @Override
    public String loginCheckCode(String phone){
        //简单生成验证码,后面完善获取验证码业务
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        String checkCode = String.valueOf(code);
        redisUtil.set(RedisConstsant.USER_LOGIN_CODE + phone, checkCode, RedisConstsant.USER_CODE_TIME, RedisConstsant.USER_CODE_TIME_UNIT);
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
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getPhone, phone)
                .eq(UserDO::getDeleted, 0)
                .one();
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
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getUsername, username)
                .eq(UserDO::getDeleted, 0)
                .one();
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

    /**
     * 更新用户信息
     * @param nickName
     * @param image
     */
    @Override
    public void updateUser(String nickName, String image, Integer gender, Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        UserDO userTemp = this.lambdaQuery()
                .eq(UserDO::getNickName, nickName)
                .ne(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (userTemp != null){
            throw new BusinessException(ResultCodeEnum.USER_NICK_NAME_EXIST);
        }
        user.setNickName(nickName);
        user.setImage(image);
        if (gender == null){
            gender = 0;
        }
        user.setGender(gender);
        this.updateById(user);
    }

    /**
     * 注销用户
     */
    @Override
    public void deleteUser(Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        this.lambdaUpdate()
                .eq(UserDO::getId, userId)
                .set(UserDO::getPhone, null)
                .set(UserDO::getUsername, null)
                .set(UserDO::getNickName, null)
                .set(UserDO::getDeleted, 1)
                .update();
    }

    /**
     * 获取当前用户信息
     * @param userId
     * @return
     */
    @Override
    public MyInfoVO getMyInfo(Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        MyInfoVO myInfoVO = new MyInfoVO();
        BeanUtil.copyProperties(user, myInfoVO);
        myInfoVO.setPhone(new StringBuilder(myInfoVO.getPhone()).replace(3, 7, "****").toString());
        return myInfoVO;
    }

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    @Override
    public UserInfoVO getUserInfo(Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtil.copyProperties(user, userInfoVO);
        return userInfoVO;
    }

    //TODO:待完善
    /**
     * 修改密码验证码
     * @param phone
     * @return
     */
    @Override
    public String updatePasswordCheckCode(String phone, Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if(user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if(!phone.equals(user.getPhone())){
            throw new BusinessException(ResultCodeEnum.USER_PHONE_ERROR);
        }
        //简单生成验证码,后面完善获取验证码业务
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        String checkCode = String.valueOf(code);
        redisUtil.set(RedisConstsant.USER_PASSWORD_CODE + phone, checkCode, RedisConstsant.USER_CODE_TIME, RedisConstsant.USER_CODE_TIME_UNIT);
        return checkCode;
    }

    /**
     * 修改密码
     * @param phone
     * @param code
     * @param newPassword
     * @param userId
     */
    @Override
    public void updatePassword(String phone, String code, String newPassword, Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if(user== null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if (!phone.equals(user.getPhone())){
            throw new BusinessException(ResultCodeEnum.USER_PHONE_ERROR);
        }
        String checkCode = (String) redisUtil.get(RedisConstsant.USER_PASSWORD_CODE + phone);
        if (!code.equals(checkCode)){
            throw new BusinessException(ResultCodeEnum.CHECK_CODE_ERROR);
        }
        redisUtil.delete(RedisConstsant.USER_PASSWORD_CODE + phone);
        String password = BCrypt.hashpw(newPassword);
        user.setPassword(password);
        this.updateById(user);
    }
}
