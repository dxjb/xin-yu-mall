package com.wcw.xinyumall.service.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.AuthDO;
import com.wcw.xinyumall.entity.vo.admin.request.LoginReqVO;


public interface AuthService extends IService<AuthDO> {
    /**
     * 管理员登录
     * @param loginReqVO
     * @return
     */
    String login(LoginReqVO loginReqVO);
}
