package com.wcw.xinyumall.service.app;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.UserDO;
import com.wcw.xinyumall.entity.vo.app.request.*;
import com.wcw.xinyumall.entity.vo.app.response.MyInfoRespVO;
import com.wcw.xinyumall.entity.vo.app.response.UserInfoRespVO;

public interface UserService extends IService<UserDO> {
    /**
     * 生成验证码
     * @param checkCodeReqVO
     * @return
     */
    public String loginCheckCode(CheckCodeReqVO checkCodeReqVO);

    /**
     * 用户注册
     * @param registerReqVO
     */
    public void register(RegisterReqVO registerReqVO);

    /**
     * 用户登录
     * @param loginReqVO
     * @return
     */
    String login(LoginReqVO loginReqVO);

    /**
     * 更新用户信息
     * @param userUpdateReqVO
     * @param userId
     */
    void updateUser(UserUpdateReqVO userUpdateReqVO, Long userId);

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
    MyInfoRespVO getMyInfo(Long userId);

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserInfoRespVO getUserInfo(Long userId);

    /**
     * 修改密码验证码
     * @param checkCodeReqVO
     * @param userId
     * @return
     */
    String updatePasswordCheckCode(CheckCodeReqVO checkCodeReqVO, Long userId);

    /**
     * 修改密码
     * @param passwordUpdateReqVO
     * @param userId
     */
    void updatePassword(PasswordUpdateReqVO passwordUpdateReqVO, Long userId);
}

