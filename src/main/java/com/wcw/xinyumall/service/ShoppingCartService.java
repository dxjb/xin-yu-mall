package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.ShoppingCartDO;
import com.wcw.xinyumall.vo.app.response.ShoppingCartRespVO;

import java.math.BigDecimal;
import java.util.List;

public interface ShoppingCartService extends IService<ShoppingCartDO> {
    /**
     * 添加购物车
     * @param productId 商品id
     * @param count 商品数量
     */
    void addShoppingCart(Long productId,Integer count);

    /**
     * 修改购物车商品数量
     * @param cartId
     * @param count
     */
    void adjustCartCount(Long cartId, Integer count);

    /**
     * 指定修改购物车商品数量
     * @param cartId
     * @param count
     */
    void updateCartCount(Long cartId,Integer count);

    /**
     * 删除购物车信息
     * @param cartId
     */
    void deleteShoppingCart(Long cartId);

    /**
     * 清空购物车
     */
    void clearCart();

    /**
     * 获取购物车列表
     * @return
     */
    List<ShoppingCartRespVO> listCart();

    /**
     * 购物车选中金额统计
     * @return
     */
    BigDecimal summaryCart();
}
