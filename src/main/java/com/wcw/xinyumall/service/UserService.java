package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.UserDO;

public interface UserService extends IService<UserDO> {
    /**
     * 生成验证码
     * @param phone
     * @return
     */
    public String checkCode(String phone);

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
}
