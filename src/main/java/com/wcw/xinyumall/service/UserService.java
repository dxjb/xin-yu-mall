package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.UserDO;
import com.wcw.xinyumall.entity.vo.MyInfoVO;
import com.wcw.xinyumall.entity.vo.UserInfoVO;

public interface UserService extends IService<UserDO> {
    /**
     * 生成验证码
     * @param phone
     * @return
     */
    public String loginCheckCode(String phone);

    /**
     * 用户注册
     * @param phone
     * @param password
     * @param checkCode
     */
    public void register(String phone, String password, String checkCode);

    /**
     * 用户登录
     * @param username
     * @param password
     * @return
     */
    String login(String username, String password);

    /**
     * 更新用户信息
     * @param nickName
     * @param image
     * @param userId
     */
    void updateUser(String nickName, String image, Integer gender, Long userId);

    /**
     * 注销用户
     * @param userId
     */
    void deleteUser(Long userId);

    /**
     * 获取当前用户信息
     * @param userId
     * @return
     */
    MyInfoVO getMyInfo(Long userId);

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 修改密码验证码
     * @param phone
     * @param userId
     * @return
     */
    String updatePasswordCheckCode(String phone,Long userId);

    /**
     * 修改密码
     * @param phone
     * @param code
     * @param newPassword
     * @param userId
     */
    void updatePassword(String phone, String code, String newPassword, Long userId);
}

