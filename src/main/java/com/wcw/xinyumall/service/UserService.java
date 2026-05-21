package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.dto.LoginDTO;
import com.wcw.xinyumall.entity.UserDO;
import com.wcw.xinyumall.vo.app.request.CheckCodeReqVO;
import com.wcw.xinyumall.vo.app.request.PasswordUpdateReqVO;
import com.wcw.xinyumall.vo.app.request.RegisterReqVO;
import com.wcw.xinyumall.vo.app.request.UserUpdateReqVO;
import com.wcw.xinyumall.vo.app.response.MyInfoRespVO;
import com.wcw.xinyumall.vo.app.response.UserInfoRespVO;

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
     * @param loginDTO
     * @return
     */
    String login(LoginDTO loginDTO);

    /**
     * 管理员登录
     * @param loginDTO
     * @return
     */
    String adminLogin(LoginDTO loginDTO);

    /**
     * 更新用户信息
     * @param userUpdateReqVO
     */
    void updateUser(UserUpdateReqVO userUpdateReqVO);

    /**
     * 注销用户
     */
    void deleteMe();

    /**
     * 获取当前用户信息
     * @return
     */
    MyInfoRespVO getMyInfo();

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserInfoRespVO getUserInfo(Long userId);

    /**
     * 修改密码验证码
     * @param checkCodeReqVO
     * @return
     */
    String updatePasswordCheckCode(CheckCodeReqVO checkCodeReqVO);

    /**
     * 修改密码
     * @param passwordUpdateReqVO
     */
    void updatePassword(PasswordUpdateReqVO passwordUpdateReqVO);
}

