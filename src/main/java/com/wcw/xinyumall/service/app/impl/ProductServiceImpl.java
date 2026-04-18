package com.wcw.xinyumall.service.app.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ProductSortUtil;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.app.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.app.response.ProductRespVO;
import com.wcw.xinyumall.mapper.app.ProductMapper;
import com.wcw.xinyumall.service.app.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service("appProductService")
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductDO> implements ProductService {

    /**
     * 分页查询商品
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param categoryId 商品分类ID
     * @param keyword 关键字
     * @param sort 排序方式
     * @param desc 是否倒序
     * @return PageResult<ProductPageRespVO>
     */
    @Override
    public PageResult<ProductPageRespVO> pageProduct(Integer pageNo, Integer pageSize, Long categoryId, String keyword, Integer sort,Integer desc) {
        LambdaQueryWrapper<ProductDO> productDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        Page<ProductDO> productDOPage = new Page<>(pageNo, pageSize);
        productDOLambdaQueryWrapper.eq(ProductDO::getDeleted,0).eq(ProductDO::getStatus,1);
        if (categoryId != null){
            productDOLambdaQueryWrapper.eq(ProductDO::getCategoryId,categoryId);
        }
        if (StrUtil.isNotBlank( keyword)){
            productDOLambdaQueryWrapper.like(ProductDO::getName,keyword);
        }
        Integer sortNum=sort*10+desc;//排序依据
        boolean result = ProductSortUtil.getSortWrapper(sortNum, productDOLambdaQueryWrapper);
        if (!result){
            throw new BusinessException(ResultCodeEnum.PRODUCT_SORT_ERROR);
        }
        Page<ProductDO> page = this.page(productDOPage, productDOLambdaQueryWrapper);
        List<ProductDO> productDOS = page.getRecords();
        List<ProductPageRespVO> productPageRespVOS = BeanUtil.copyToList(productDOS, ProductPageRespVO.class);
        return new PageResult<>(page.getTotal(),productPageRespVOS);
    }

    /**
     * 查询商品详情
     * @param id 商品ID
     * @return ProductRespVO
     */
    @Override
    public ProductRespVO getProduct(Long id) {
        ProductDO productDO = this.lambdaQuery().eq(ProductDO::getId, id)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        if (productDO.getStatus() == 0){
            throw new BusinessException(ResultCodeEnum.PRODUCT_OFF_SALE);
        }
        ProductRespVO productRespVO = BeanUtil.copyProperties(productDO, ProductRespVO.class);
        return productRespVO;
    }
}
