package com.wcw.xinyumall.mapper.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.UserDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("appUserMapper")
public interface UserMapper extends BaseMapper<UserDO> {
}
