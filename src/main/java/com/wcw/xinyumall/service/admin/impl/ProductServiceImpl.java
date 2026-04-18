package com.wcw.xinyumall.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.entity.pojo.CategoryDO;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductRespVO;
import com.wcw.xinyumall.mapper.admin.ProductMapper;
import com.wcw.xinyumall.service.admin.CategoryService;
import com.wcw.xinyumall.service.admin.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("adminProductService")
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductDO> implements ProductService {

    @Resource
    private CategoryService adminCategoryService;

    /**
     * 添加商品
     * @param productAddReqVO 添加商品参数
     */
    @Override
    public void addProduct(ProductAddReqVO productAddReqVO) {
        ProductDO product = new ProductDO();
        BeanUtil.copyProperties(productAddReqVO,product);
        String name = productAddReqVO.getName();
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getName, name).eq(ProductDO::getDeleted, 0).one();
        if (productDO != null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_EXIST);
        }
        Long categoryId = productAddReqVO.getCategoryId();
        CategoryDO categoryDO = adminCategoryService.lambdaQuery().eq(CategoryDO::getId, categoryId).eq(CategoryDO::getDeleted, 0).one();
        if (categoryDO == null){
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
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getId, productId).eq(ProductDO::getDeleted, 0).one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        boolean delete = this.lambdaUpdate()
                .eq(ProductDO::getId, productId)
                .set(ProductDO::getDeleted, 1).update();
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
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getId, productId).eq(ProductDO::getDeleted, 0).one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        Long categoryId = productUpdateReqVO.getCategoryId();
        CategoryDO categoryDO = adminCategoryService.lambdaQuery().eq(CategoryDO::getId, categoryId).eq(CategoryDO::getDeleted, 0).one();
        if (categoryDO == null){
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
     * 获取商品信息
     * @param productId 商品id
     * @return ProductRespVO
     */
    @Override
    public ProductRespVO getProduct(Long productId) {
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getId, productId).eq(ProductDO::getDeleted, 0).one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        ProductRespVO productRespVO = new ProductRespVO();
        BeanUtil.copyProperties(productDO,productRespVO);
        return productRespVO;
    }

    /***
     * 分页查询商品
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param categoryId 分类id
     * @param status 状态
     * @param name 商品名称
     * @return PageResult<ProductPageRespVO>
     */
    @Override
    public PageResult<ProductPageRespVO> pageProduct(Integer pageNo, Integer pageSize, Long categoryId, Long status, String name) {
        Page<ProductDO> productPage = new Page<>(pageNo, pageSize);
        Page<ProductDO> page = this.lambdaQuery().eq(ProductDO::getDeleted, 0)
                .like(StrUtil.isNotBlank(name), ProductDO::getName, name)
                .eq(categoryId != null, ProductDO::getCategoryId, categoryId)
                .eq(status != null, ProductDO::getStatus, status)
                .page(productPage);
        List<ProductDO> records = page.getRecords();
        List<ProductPageRespVO> productPageRespVOS = BeanUtil.copyToList(records, ProductPageRespVO.class);
        Long total = page.getTotal();
        return new PageResult<>(total,productPageRespVOS);
    }

    /**
     * 上下架商品
     * @param productStatusReqVO 上下架参数
     * @param productId 商品id
     */
    @Override
    public void updateProductStatus(ProductStatusReqVO productStatusReqVO, Long productId) {
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getId, productId)
                .eq(ProductDO::getDeleted, 0).one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        Integer status = productStatusReqVO.getStatus();
        if (status.equals(productDO.getStatus())){
            if (status == 0){
                throw new BusinessException(ResultCodeEnum.PRODUCT_OFF_SALE);
            }
            else{
                throw new BusinessException(ResultCodeEnum.PRODUCT_ON_SALE);
            }
        }
        boolean update = this.lambdaUpdate()
                .eq(ProductDO::getId, productId)
                .set(ProductDO::getStatus, status).update();
        if (!update){
            throw new BusinessException(ResultCodeEnum.PRODUCT_UPDATE_FAIL);
        }
    }
}
