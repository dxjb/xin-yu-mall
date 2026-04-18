package com.wcw.xinyumall.service.app.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.vo.app.response.ChildrenCategoryRespVO;
import com.wcw.xinyumall.mapper.app.CategoryMapper;
import com.wcw.xinyumall.service.app.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("appCategoryService")
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, CategoryDO> implements CategoryService {
    /**
     * 获取子分类
     * @return 子分类
     */
    @Override
    public List<ChildrenCategoryRespVO> getChildrenCategory(Long parentId) {
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .eq(CategoryDO::getDeleted, 0)
                .one();
        if (categoryParentDO==null){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if (categoryParentDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.CATEGORY_DISABLE);
        }
        List<CategoryDO> categorys = this.lambdaQuery()
                .eq(CategoryDO::getParentId, parentId)
                .eq(CategoryDO::getDeleted, 0)
                .eq(CategoryDO::getStatus, 1)
                .ne(CategoryDO::getId,0)
                .orderByAsc(CategoryDO::getSort)
                .list();
        return BeanUtil.copyToList(categorys, ChildrenCategoryRespVO.class);
    }
}
