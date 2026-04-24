package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryTreeRespVO;
import com.wcw.xinyumall.entity.vo.app.response.ChildrenCategoryRespVO;
import com.wcw.xinyumall.mapper.CategoryMapper;
import com.wcw.xinyumall.service.CategoryService;
import com.wcw.xinyumall.service.ProductService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, CategoryDO> implements CategoryService {

    @Lazy
    @Resource
    private ProductService productService;

    /**
     * 获取子分类
     * @return 子分类
     */
    @Override
    public List<ChildrenCategoryRespVO> getChildrenCategory(Long parentId) {
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .one();
        if (categoryParentDO==null||categoryParentDO.getDeleted()==1){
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

    /**
     * 获取分类列表
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param level 分类等级
     * @param keyword 关键字
     * @param status 状态
     * @return 分类列表
     */
    @Override
    public PageResult<CategoryPageRespVO> pageCategory(Integer pageNo, Integer pageSize, Integer level, String keyword, Integer status) {
        Page<CategoryDO> categoryDOPage = new Page<>(pageNo, pageSize);
        Page<CategoryDO> page = this.lambdaQuery()
                .eq(CategoryDO::getDeleted, 0)
                .ne(CategoryDO::getId,0)
                .like(StrUtil.isNotBlank( keyword),CategoryDO::getName, keyword)
                .eq(level!=null,CategoryDO::getLevel, level)
                .eq(status!=null,CategoryDO::getStatus, status)
                .orderByAsc(CategoryDO::getSort)
                .page(categoryDOPage);
        List<CategoryDO> records = page.getRecords();
        List<CategoryPageRespVO> categoryPageRespVOS = BeanUtil.copyToList(records, CategoryPageRespVO.class);
        Long total = page.getTotal();
        return new PageResult<>(total,categoryPageRespVOS);
    }

    /**
     * 获取分类树
     * @return 分类树
     */
    @Override
    public List<CategoryTreeRespVO> getCategoryTree() {
        List<CategoryDO> list = this.lambdaQuery()
                .eq(CategoryDO::getDeleted, 0)
                .ne(CategoryDO::getId,0)
                .orderByAsc(CategoryDO::getSort)
                .list();
        Map<Long, CategoryTreeRespVO> map = new HashMap<>();
        for(CategoryDO categoryDO : list){
            CategoryTreeRespVO categoryTreeRespVO = BeanUtil.copyProperties(categoryDO, CategoryTreeRespVO.class);
            map.put(categoryDO.getId(), categoryTreeRespVO);
        }
        List<CategoryTreeRespVO> categoryTree = new ArrayList<>();
        for(CategoryDO categoryDO : list){
            if(categoryDO.getParentId()==0){
                categoryTree.add(map.get(categoryDO.getId()));
            }
            else{
                CategoryTreeRespVO parent = map.get(categoryDO.getParentId());
                if(parent!=null){
                    parent.getChildren().add(map.get(categoryDO.getId()));
                }
            }
        }
        return categoryTree;
    }

    /**
     * 获取分类
     * @param id 分类id
     * @return 分类
     */
    @Override
    public CategoryRespVO getCategory(Long id) {
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, id)
                .one();
        if (categoryDO == null || categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        return BeanUtil.copyProperties(categoryDO, CategoryRespVO.class);
    }

    /**
     * 添加分类
     * @param categoryAddReqVO 分类信息
     */
    @Override
    public void addCategory(CategoryAddReqVO categoryAddReqVO) {
        String name = categoryAddReqVO.getName();
        CategoryDO category = this.lambdaQuery()
                .eq(CategoryDO::getName, name)
                .eq(CategoryDO::getDeleted, 0)
                .one();
        if (category != null){
            throw new BusinessException(ResultCodeEnum.CATEGORY_EXIST);
        }
        Long parentId = categoryAddReqVO.getParentId();
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .one();
        if(categoryParentDO==null||categoryParentDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_NOT_EXIST);
        }
        if(categoryParentDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_DISABLE);
        }
        if(categoryParentDO.getLevel()>=3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_MAX);
        }
        CategoryDO categoryDO = BeanUtil.copyProperties(categoryAddReqVO, CategoryDO.class);
        categoryDO.setLevel(categoryParentDO.getLevel()+1);
        categoryDO.setPath(categoryParentDO.getPath()+"/"+categoryParentDO.getId());
        boolean save = this.save(categoryDO);
        if (!save){
            throw new BusinessException(ResultCodeEnum.CATEGORY_ADD_FAIL);
        }
    }

    /**
     * 修改分类
     * @param categoryId 分类id
     * @param categoryUpdateReqVO 分类信息
     */
    @Override
    public void updateCategory(Long categoryId, CategoryUpdateReqVO categoryUpdateReqVO) {
        String name = categoryUpdateReqVO.getName();
        CategoryDO category = this.lambdaQuery()
                .eq(CategoryDO::getName, name)
                .eq(CategoryDO::getDeleted, 0)
                .ne(CategoryDO::getId, categoryId)
                .one();
        if (category != null){
            throw new BusinessException(ResultCodeEnum.CATEGORY_EXIST);
        }
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null || categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        Long parentId = categoryUpdateReqVO.getParentId();
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .one();
        if(categoryParentDO==null || categoryParentDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_NOT_EXIST);
        }
        if(categoryParentDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_DISABLE);
        }
        CategoryDO categoryUpdateDO = BeanUtil.copyProperties(categoryUpdateReqVO, CategoryDO.class);
        categoryUpdateDO.setLevel(categoryParentDO.getLevel()+1);
        categoryUpdateDO.setPath(categoryParentDO.getPath()+"/"+categoryParentDO.getId());
        categoryUpdateDO.setId(categoryId);
        boolean update = this.updateById(categoryUpdateDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
        }
    }

    /**
     * 修改分类状态
     * @param categoryId 分类id
     * @param categoryStatusReqVO 分类状态信息
     */
    @Override
    public void updateCategoryStatus(Long categoryId, CategoryStatusReqVO categoryStatusReqVO) {
        Integer status = categoryStatusReqVO.getStatus();
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null||categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if (status==1){
            if(categoryDO.getStatus()==1){
                throw new BusinessException(ResultCodeEnum.CATEGORY_ENABLE);
            }
            boolean update = this.lambdaUpdate()
                    .eq(CategoryDO::getId, categoryId)
                    .set(CategoryDO::getStatus, 1)
                    .update();
            if (!update){
                throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
            }
        }
        else{
            if(categoryDO.getStatus()==0){
                throw new BusinessException(ResultCodeEnum.CATEGORY_DISABLE);
            }
            String path = categoryDO.getPath();
            List<CategoryDO> list = this.lambdaQuery()
                    .likeRight(CategoryDO::getPath,path+"/"+categoryDO.getId())
                    .eq(CategoryDO::getDeleted, 0)
                    .eq(CategoryDO::getStatus, 1)
                    .list();
            if (!list.isEmpty()){
                throw new BusinessException(ResultCodeEnum.CATEGORY_CHILD_ENABLE);
            }
            List<ProductDO> products= productService.lambdaQuery()
                    .eq(ProductDO::getCategoryId, categoryId)
                    .eq(ProductDO::getDeleted, 0)
                    .eq(ProductDO::getStatus, 1)
                    .list();
            if (!products.isEmpty()){
                throw new BusinessException(ResultCodeEnum.CATEGORY_PRODUCT_ON_SALE);
            }
            boolean update = this.lambdaUpdate()
                    .eq(CategoryDO::getId, categoryId)
                    .set(CategoryDO::getStatus, 0)
                    .update();
            if (!update){
                throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
            }
        }
    }

    /**
     * 删除分类
     * @param categoryId 分类id
     */
    @Override
    public void deleteCategory(Long categoryId) {
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null||categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        String path = categoryDO.getPath();
        List<CategoryDO> list = this.lambdaQuery()
                .likeRight(CategoryDO::getPath, path+"/"+categoryDO.getId())
                .eq(CategoryDO::getDeleted, 0)
                .list();
        if (!list.isEmpty()){
            throw new BusinessException(ResultCodeEnum.CATEGORY_CHILD_EXIST);
        }
        List<ProductDO> products = productService.lambdaQuery()
                .eq(ProductDO::getCategoryId, categoryId)
                .eq(ProductDO::getDeleted, 0)
                .list();
        if (!products.isEmpty()){
            throw new BusinessException(ResultCodeEnum.CATEGORY_HAVE_PRODUCT);
        }
        boolean update = this.lambdaUpdate()
                .eq(CategoryDO::getId, categoryId)
                .set(CategoryDO::getDeleted, 1)
                .update();
        if (!update){
            throw new BusinessException(ResultCodeEnum.CATEGORY_DELETE_FAIL);
        }
    }
}
