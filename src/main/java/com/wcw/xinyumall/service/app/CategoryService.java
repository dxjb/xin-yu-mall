package com.wcw.xinyumall.service.app;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.vo.app.response.ChildrenCategoryRespVO;

import java.util.List;

public interface CategoryService extends IService<CategoryDO> {
    /**
     * 获取子分类
     * @param parentId
     * @return 子分类
     */
    List<ChildrenCategoryRespVO> getChildrenCategory(Long parentId);
}
