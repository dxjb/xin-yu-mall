package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ProductSortUtil;
import com.wcw.xinyumall.entity.dto.ProductPageDTO;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.mapper.ProductMapper;
import com.wcw.xinyumall.service.CategoryService;
import com.wcw.xinyumall.service.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductDO> implements ProductService {

    @Resource
    private CategoryService categoryService;

    /**
     * 分页查询商品
     * @return PageResult<ProductPageRespVO>
     */
    @Override
    public PageResult<ProductDO> pageProduct(ProductPageDTO productPageDTO) {
        Integer pageNo = productPageDTO.getPageNo();
        Integer pageSize = productPageDTO.getPageSize();
        Long categoryId = productPageDTO.getCategoryId();
        String keyword = productPageDTO.getKeyword();
        Integer sort = productPageDTO.getSort();
        Integer desc = productPageDTO.getDesc();
        Long status = productPageDTO.getStatus();
        Integer isAdmin = productPageDTO.getIsAdmin();
        LambdaQueryWrapper<ProductDO> productDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        Page<ProductDO> productDOPage = new Page<>(pageNo, pageSize);
        if (isAdmin == 0){
            productDOLambdaQueryWrapper.eq(ProductDO::getDeleted,0);
        }
        if (status != null){
            productDOLambdaQueryWrapper.eq(ProductDO::getStatus,status);
        }
        if (categoryId != null){
            productDOLambdaQueryWrapper.eq(ProductDO::getCategoryId,categoryId);
        }
        if (StrUtil.isNotBlank(keyword)){
            productDOLambdaQueryWrapper.like(ProductDO::getName,keyword);
        }
        Integer sortNum=sort*10+desc;//排序依据
        boolean result = ProductSortUtil.getSortWrapper(sortNum, productDOLambdaQueryWrapper);
        if (!result){
            throw new BusinessException(ResultCodeEnum.PRODUCT_SORT_ERROR);
        }
        Page<ProductDO> page = this.page(productDOPage, productDOLambdaQueryWrapper);
        List<ProductDO> productDOS = page.getRecords();
        return new PageResult<>(page.getTotal(),productDOS);
    }

    /**
     * 查询商品详情
     * @param id 商品ID
     * @param isAdmin 是否是管理员
     * @return ProductRespVO
     */
    @Override
    public ProductDO getProduct(Long id,Integer isAdmin) {
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, id)
                .one();
        if (productDO == null || isAdmin == 0 && productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        if (isAdmin==0 && productDO.getStatus() == 0){
            throw new BusinessException(ResultCodeEnum.PRODUCT_OFF_SALE);
        }
        return productDO;
    }

    /**
     * 添加商品
     * @param productAddReqVO 添加商品参数
     */
    @Override
    public void addProduct(ProductAddReqVO productAddReqVO) {
        ProductDO product = new ProductDO();
        BeanUtil.copyProperties(productAddReqVO,product);
        String name = productAddReqVO.getName();
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getName, name)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (productDO != null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_EXIST);
        }
        Long categoryId = productAddReqVO.getCategoryId();
        CategoryDO categoryDO = categoryService.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if (categoryDO == null||categoryDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if(categoryDO.getLevel() < 3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }
        boolean save = this.save(product);
        if (!save){
            throw new BusinessException(ResultCodeEnum.PRODUCT_ADD_FAIL);
        }
    }

    /**
     * 删除商品
     * @param productId 删除商品id
     */
    @Override
    public void deleteProduct(Long productId) {
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        boolean delete = this.lambdaUpdate()
                .eq(ProductDO::getId, productId)
                .set(ProductDO::getDeleted, 1)
                .update();
        if (!delete){
            throw new BusinessException(ResultCodeEnum.PRODUCT_DELETE_FAIL);
        }
    }

    /**
     * 修改商品
     * @param productId 修改商品id
     * @param productUpdateReqVO 修改商品参数
     */
    @Override
    public void updateProduct(Long productId, ProductUpdateReqVO productUpdateReqVO) {
        String name = productUpdateReqVO.getName();
        ProductDO product = this.lambdaQuery()
                .ne(ProductDO::getId, productId)
                .eq(ProductDO::getName, name)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (product != null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_EXIST);
        }
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        Long categoryId = productUpdateReqVO.getCategoryId();
        CategoryDO categoryDO = categoryService.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if (categoryDO == null||categoryDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if(categoryDO.getLevel() < 3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }
        ProductDO productAddDO = new ProductDO();
        BeanUtil.copyProperties(productUpdateReqVO,productAddDO);
        productAddDO.setId(productId);
        boolean update = this.updateById(productAddDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.PRODUCT_UPDATE_FAIL);
        }
    }

    /**
     * 修改商品状态
     * @param productId 商品id
     */
    @Override
    public void updateProductStatus(Long productId) {
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        boolean update;
        if (productDO.getStatus() == 1){
            update = this.lambdaUpdate()
                    .eq(ProductDO::getId, productId)
                    .set(ProductDO::getStatus, 0)
                    .update();
        }
        else{
            update = this.lambdaUpdate()
                    .eq(ProductDO::getId, productId)
                    .set(ProductDO::getStatus, 1)
                    .update();
        }
        if (!update){
            throw new BusinessException(ResultCodeEnum.PRODUCT_UPDATE_FAIL);
        }
    }
}
