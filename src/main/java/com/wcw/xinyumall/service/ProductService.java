package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.entity.dto.ProductPageDTO;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductUpdateReqVO;

public interface ProductService extends IService<ProductDO> {

    /**
     * 分页查询商品
     * @param productPageDTO
     * @return PageResult<ProductPageRespVO>
     */
    PageResult<ProductDO> pageProduct(ProductPageDTO productPageDTO);

    /**
     * 查询商品详情
     * @param id 商品ID
     * @param isAdmin 是否是管理员
     * @return ProductRespVO
     */
    ProductDO getProduct(Long id,Integer isAdmin);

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
     * 上下架商品
     * @param productId
     */
    void updateProductStatus(Long productId);
}
