package com.wcw.xinyumall.mapper.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository("adminCategoryMapper")
public interface CategoryMapper extends BaseMapper<CategoryDO> {
}
