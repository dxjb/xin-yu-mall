package com.wcw.xinyumall.service.app.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.entity.pojo.ProductDO;
import com.wcw.xinyumall.entity.pojo.ShoppingCartDO;
import com.wcw.xinyumall.entity.vo.app.response.ShoppingCartRespVO;
import com.wcw.xinyumall.mapper.app.ShoppingCartMapper;
import com.wcw.xinyumall.service.app.ProductService;
import com.wcw.xinyumall.service.app.ShoppingCartService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service("appShoppingCartService")
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCartDO> implements ShoppingCartService {

    @Resource
    private ProductService appProductService;
    @Resource
    private ShoppingCartMapper shoppingCartMapper;

    /**
     * 添加购物车
     * @param userId 用户id
     * @param productId 商品id
     * @param count 商品数量
     */
    @Override
    public void addShoppingCart(Long userId,Long productId,Integer count) {
        ProductDO productDO = appProductService.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (productDO == null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        if(productDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.PRODUCT_OFF_SALE);
        }
        ShoppingCartDO shoppingCart = this.lambdaQuery()
                .eq(ShoppingCartDO::getUserId, userId)
                .eq(ShoppingCartDO::getProductId, productId)
                .one();
        if (shoppingCart == null){
            //新增
            shoppingCart = new ShoppingCartDO();
            shoppingCart.setUserId(userId);
            shoppingCart.setProductId(productId);
            shoppingCart.setCount(count);
            shoppingCart.setProductName(productDO.getName());
            shoppingCart.setProductCover(productDO.getCover());
            shoppingCart.setProductPrice(productDO.getPrice());
            boolean save = this.save(shoppingCart);
            if (!save){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ADD_FAIL);
            }
        }
        else{
            //添加数量
            count=count+shoppingCart.getCount();
            shoppingCart.setCount(count);
            boolean update = this.updateById(shoppingCart);
            if (!update){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_COUNT_UPDATE_FAIL);
            }
        }
    }

    /**
     * 修改购物车商品数量
     * @param cartId 购物车id
     * @param count 购物车商品数量
     */
    @Override
    public void adjustCartCount(Long cartId, Integer count) {
        ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                .eq(ShoppingCartDO::getId, cartId)
                .one();
        if (shoppingCartDO == null){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
        }
        count=count+shoppingCartDO.getCount();
        if (count<=0){
            boolean delete = this.removeById(shoppingCartDO);
            if (!delete){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_DELETE_FAIL);
            }
        }
        else{
            shoppingCartDO.setCount(count);
            boolean update = this.updateById(shoppingCartDO);
            if (!update){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_COUNT_UPDATE_FAIL);
            }
        }
    }

    /**
     * 指定修改购物车商品数量
     * @param cartId
     * @param count
     */
    @Override
    public void updateCartCount(Long cartId, Integer count) {
        ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                .eq(ShoppingCartDO::getId, cartId)
                .one();
        if (shoppingCartDO == null){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
        }
        shoppingCartDO.setCount(count);
        boolean update = this.updateById(shoppingCartDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_COUNT_UPDATE_FAIL);
        }
    }

    /**
     * 删除购物车信息
     * @param cartId
     */
    @Override
    public void deleteShoppingCart(Long cartId) {
        ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                .eq(ShoppingCartDO::getId, cartId)
                .one();
        if (shoppingCartDO == null){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
        }
        boolean delete = this.removeById(shoppingCartDO);
        if (!delete){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_DELETE_FAIL);
        }
    }

    /**
     * 清空购物车
     * @param userId
     */
    @Override
    public void clearCart(Long userId) {
        this.lambdaUpdate()
                .eq(ShoppingCartDO::getUserId, userId)
                .remove();
    }

    /**
     * 获取购物车列表
     * @param userId
     * @return
     */
    @Override
    public List<ShoppingCartRespVO> listCart(Long userId) {
        List<ShoppingCartDO> shoppingCarts = this.lambdaQuery()
                .eq(ShoppingCartDO::getUserId, userId)
                .list();
        return BeanUtil.copyToList(shoppingCarts, ShoppingCartRespVO.class);
    }

    /**
     * 购物车选中金额统计
     * @param userId
     * @return
     */
    @Override
    public BigDecimal summaryCart(Long userId) {
        return shoppingCartMapper.summaryCart(userId);
    }
}
