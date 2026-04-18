package com.wcw.xinyumall.mapper.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("adminProductMapper")
public interface ProductMapper extends BaseMapper<ProductDO> {
}
