package com.wcw.xinyumall.mapper.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("appCategoryMapper")
public interface CategoryMapper extends BaseMapper<CategoryDO> {
}
