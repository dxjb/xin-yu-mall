package com.wcw.xinyumall.service.app;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.vo.app.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.app.response.ProductRespVO;

public interface ProductService extends IService<ProductDO> {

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
    PageResult<ProductPageRespVO> pageProduct(Integer pageNo,Integer pageSize,Long categoryId, String keyword, Integer sort,Integer desc);

    /**
     * 查询商品详情
     * @param id 商品ID
     * @return ProductRespVO
     */
    ProductRespVO getProduct(Long id);
}
