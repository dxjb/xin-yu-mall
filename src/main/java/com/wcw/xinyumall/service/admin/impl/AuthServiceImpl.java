package com.wcw.xinyumall.service.admin.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.JwtUtil;
import com.wcw.xinyumall.entity.pojo.AuthDO;
import com.wcw.xinyumall.entity.vo.admin.request.LoginReqVO;
import com.wcw.xinyumall.mapper.admin.AuthMapper;
import com.wcw.xinyumall.service.admin.AuthService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("adminAuthService")
@Slf4j
public class AuthServiceImpl extends ServiceImpl<AuthMapper, AuthDO> implements AuthService{

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 管理员登录
     * @param loginReqVO 登录请求参数
     * @return  token
     */
    @Override
    public String login(LoginReqVO loginReqVO){
        String username = loginReqVO.getAdminName();
        String password = loginReqVO.getPassword();
        AuthDO auth = this.lambdaQuery()
                .eq(AuthDO::getUsername, username)
                .eq(AuthDO::getDeleted, 0)
                .one();
        if (auth == null){
            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if (BCrypt.checkpw(auth.getPassword(),password)){
            throw new BusinessException(ResultCodeEnum.USER_OR_PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(auth.getId());
        log.info("用户{}登录成功,生成token: {}",auth.getUsername(), token);
        return token;
    }
}
