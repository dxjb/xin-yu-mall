package com.wcw.xinyumall.service.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductRespVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;

public interface ProductService extends IService<ProductDO> {

    /**
     * 添加商品
     * @param productAddReqVO
     */
    void addProduct(ProductAddReqVO productAddReqVO);

    /**
     * 删除商品
     * @param productId
     */
    void deleteProduct(Long productId);

    /**
     * 修改商品
     * @param productId
     * @param productUpdateReqVO
     */
    void updateProduct(Long productId, ProductUpdateReqVO productUpdateReqVO);

    /**
     * 获取商品详情
     * @param productId
     * @return
     */
    ProductRespVO getProduct(@Min(value = 1L, message = "商品ID不能小于1") Long productId);

    /**
     * 分页获取商品列表
     * @param pageNo
     * @param pageSize
     * @param categoryId
     * @param status
     * @param name
     * @return
     */
    PageResult<ProductPageRespVO> pageProduct(Integer pageNo, Integer pageSize, Long categoryId, Long status, String name);

    /**
     * 上下架商品
     * @param productStatusReqVO
     * @param productId
     */
    void updateProductStatus(ProductStatusReqVO productStatusReqVO,Long productId);
}
