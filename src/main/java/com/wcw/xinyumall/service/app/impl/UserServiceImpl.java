package com.wcw.xinyumall.service.app.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.constants.RedisConstsants;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.pojo.UserDO;
import com.wcw.xinyumall.entity.vo.app.request.*;
import com.wcw.xinyumall.entity.vo.app.response.MyInfoRespVO;
import com.wcw.xinyumall.entity.vo.app.response.UserInfoRespVO;
import com.wcw.xinyumall.mapper.app.UserMapper;
import com.wcw.xinyumall.service.app.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service("appUserService")
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private JwtUtil jwtUtil;


    //TODO:待完善
    /**
     * 生成验证码
     * @param checkCodeReqVO 验证码请求参数
     * @return 验证码
     */
    @Override
    public String loginCheckCode(CheckCodeReqVO checkCodeReqVO){
        String phone = checkCodeReqVO.getPhone();
        //简单生成验证码,后面完善获取验证码业务
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        String checkCode = String.valueOf(code);
        redisUtil.set(RedisConstsants.USER_LOGIN_CODE + phone, checkCode, RedisConstsants.USER_CODE_TIME, RedisConstsants.USER_CODE_TIME_UNIT);
        return checkCode;
    }

    /**
     * 用户注册
     * @param registerReqVO 注册请求参数
     */
    @Override
    public void register(RegisterReqVO registerReqVO){
        String phone = registerReqVO.getPhone();
        String code = registerReqVO.getCheckCode();
        String password = registerReqVO.getPassword();
        String checkCode = (String) redisUtil.get(RedisConstsants.USER_LOGIN_CODE + phone);
        if (!code.equals(checkCode)){
            throw new BusinessException(ResultCodeEnum.CHECK_CODE_ERROR);
        }
        redisUtil.delete(RedisConstsants.USER_LOGIN_CODE + phone);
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
        boolean save = this.save(userDO);
        if (!save){
            throw new BusinessException(ResultCodeEnum.USER_REGISTER_FAIL);
        }
    }

    /**
     * 用户登录
     * @param loginReqVO 登录请求参数
     * @return  token
     */
    @Override
    public String login(LoginReqVO loginReqVO){
        String username = loginReqVO.getUsername();
        String password = loginReqVO.getPassword();
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getUsername, username)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if (!BCrypt.checkpw(password,user.getPassword())){
            throw new BusinessException(ResultCodeEnum.USER_OR_PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(user.getId());
        log.info("用户{}登录成功,生成token: {}",user.getUsername(), token);
        return token;
    }

    /**
     * 更新用户信息
     * @param userUpdateReqVO 更新用户信息请求参数
     */
    @Override
    public void updateUser(UserUpdateReqVO userUpdateReqVO, Long userId) {
        String nickName = userUpdateReqVO.getNickName();
        String image = userUpdateReqVO.getImage();
        Integer gender = userUpdateReqVO.getGender();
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
        boolean update = this.updateById(user);
        if (!update){
            throw new BusinessException(ResultCodeEnum.USER_UPDATE_FAIL);
        }
    }

    /**
     * 注销用户
     * @param userId 用户id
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
        boolean delete = this.lambdaUpdate()
                .eq(UserDO::getId, userId)
                .set(UserDO::getPhone, null)
                .set(UserDO::getUsername, null)
                .set(UserDO::getNickName, null)
                .set(UserDO::getDeleted, 1)
                .update();
        if (!delete){
            throw new BusinessException(ResultCodeEnum.USER_DELETE_FAIL);
        }
    }

    /**
     * 获取当前用户信息
     * @param userId 用户id
     * @return 用户信息
     */
    @Override
    public MyInfoRespVO getMyInfo(Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        MyInfoRespVO myInfoRespVO = new MyInfoRespVO();
        BeanUtil.copyProperties(user, myInfoRespVO);
        myInfoRespVO.setPhone(new StringBuilder(myInfoRespVO.getPhone()).replace(3, 7, "****").toString());
        return myInfoRespVO;
    }

    /**
     * 获取用户信息
     * @param userId  用户
     * @return 用户信息
     */
    @Override
    public UserInfoRespVO getUserInfo(Long userId) {
        UserDO user = this.lambdaQuery()
                .eq(UserDO::getId, userId)
                .eq(UserDO::getDeleted, 0)
                .one();
        if (user == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        UserInfoRespVO userInfoRespVO = new UserInfoRespVO();
        BeanUtil.copyProperties(user, userInfoRespVO);
        return userInfoRespVO;
    }

    //TODO:待完善
    /**
     * 修改密码验证码
     * @param checkCodeReqVO 修改密码验证码请求参数
     * @return 验证码
     */
    @Override
    public String updatePasswordCheckCode(CheckCodeReqVO checkCodeReqVO, Long userId) {
        String phone = checkCodeReqVO.getPhone();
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
        redisUtil.set(RedisConstsants.USER_PASSWORD_CODE + phone, checkCode, RedisConstsants.USER_CODE_TIME, RedisConstsants.USER_CODE_TIME_UNIT);
        return checkCode;
    }

     /**
     * 修改密码
     * @param passwordUpdateReqVO 修改密码请求参数
     * @param userId 用户id
     */
    @Override
    public void updatePassword(PasswordUpdateReqVO passwordUpdateReqVO, Long userId) {
        String phone = passwordUpdateReqVO.getPhone();
        String code = passwordUpdateReqVO.getCheckCode();
        String newPassword = passwordUpdateReqVO.getNewPassword();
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
        String checkCode = (String) redisUtil.get(RedisConstsants.USER_PASSWORD_CODE + phone);
        if (!code.equals(checkCode)){
            throw new BusinessException(ResultCodeEnum.CHECK_CODE_ERROR);
        }
        redisUtil.delete(RedisConstsants.USER_PASSWORD_CODE + phone);
        String password = BCrypt.hashpw(newPassword);
        user.setPassword(password);
        boolean update = this.updateById(user);
        if (!update){
            throw new BusinessException(ResultCodeEnum.USER_UPDATE_FAIL);
        }
    }
}
