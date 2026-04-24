package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryTreeRespVO;
import com.wcw.xinyumall.entity.vo.app.response.ChildrenCategoryRespVO;

import java.util.List;

public interface CategoryService extends IService<CategoryDO> {
    /**
     * 获取子分类
     * @param parentId
     * @return 子分类
     */
    List<ChildrenCategoryRespVO> getChildrenCategory(Long parentId);

    /**
     * 获取分类列表
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param level 分类等级
     * @param keyword 关键字
     * @param status 状态
     * @return 分类列表
     */
    PageResult<CategoryPageRespVO> pageCategory(Integer pageNo, Integer pageSize, Integer level, String keyword, Integer status);

    /**
     * 获取分类树
     * @return 分类树
     */
    List<CategoryTreeRespVO> getCategoryTree();

    /**
     * 获取分类详情
     * @param id 分类id
     * @return 分类详情
     */
    CategoryRespVO getCategory(Long id);

    /**
     * 添加分类
     * @param categoryAddReqVO 添加分类参数
     */
    void addCategory(CategoryAddReqVO categoryAddReqVO);

    /**
     * 修改分类
     * @param categoryId 分类id
     * @param categoryUpdateReqVO 修改分类参数
     */
    void updateCategory(Long categoryId, CategoryUpdateReqVO categoryUpdateReqVO);

    /**
     * 修改分类状态
     * @param categoryId 分类id
     * @param categoryStatusReqVO 修改分类状态参数
     */
    void updateCategoryStatus(Long categoryId, CategoryStatusReqVO categoryStatusReqVO);

    /**
     * 删除分类
     * @param categoryId 分类id
     */
    void deleteCategory(Long categoryId);
}
