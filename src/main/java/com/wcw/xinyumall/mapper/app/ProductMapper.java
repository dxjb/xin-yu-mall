package com.wcw.xinyumall.mapper.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("appProductMapper")
public interface ProductMapper extends BaseMapper<ProductDO> {
}
