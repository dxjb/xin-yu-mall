package com.wcw.xinyumall.mapper.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.AuthDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("adminAuthMapper")
public interface AuthMapper extends BaseMapper<AuthDO> {
}
