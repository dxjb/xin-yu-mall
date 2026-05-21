package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.entity.ShoppingCartDO;
import com.wcw.xinyumall.vo.app.response.ShoppingCartRespVO;
import com.wcw.xinyumall.mapper.ShoppingCartMapper;
import com.wcw.xinyumall.service.ProductService;
import com.wcw.xinyumall.service.ShoppingCartService;
import jakarta.annotation.Resource;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.SHOPPING_CART_LOCK;

@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCartDO> implements ShoppingCartService {

    @Resource
    private ProductService productServiceImpl;
    @Resource
    private ShoppingCartMapper shoppingCartMapper;
    @Resource
    private RedissonClient redissonClient;

    /**
     * 添加购物车
     * @param productId 商品id
     * @param count 商品数量
     */
    @Override
    public void addShoppingCart(Long productId,Integer count) {
        Long userId = ContextUtil.getUserId();
        RLock lock = redissonClient.getLock(SHOPPING_CART_LOCK+ "userId:"+userId + "productId:"+ productId);
        lock.lock();
        try {
            ProductDO productDO = productServiceImpl.lambdaQuery()
                    .eq(ProductDO::getId, productId)
                    .one();
            if (productDO == null||productDO.getDeleted()==1){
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
        } catch (BusinessException e) {
            throw e;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 修改购物车商品数量
     * @param cartId 购物车id
     * @param count 购物车商品数量
     */
    @Override
    public void adjustCartCount(Long cartId, Integer count) {
        Long userId = ContextUtil.getUserId();
        RLock lock = redissonClient.getLock(SHOPPING_CART_LOCK + cartId);
        lock.lock();
        try {
            ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                    .eq(ShoppingCartDO::getId, cartId)
                    .one();
            if (shoppingCartDO == null){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
            }
            if (!shoppingCartDO.getUserId().equals(userId)){
                throw new BusinessException(ResultCodeEnum.FORBIDDEN);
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
        } catch (BusinessException e) {
            throw e;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 修改购物车商品数量为指定数量
     * @param cartId
     * @param count
     */
    @Override
    public void updateCartCount(Long cartId, Integer count) {
        Long userId = ContextUtil.getUserId();
        RLock lock = redissonClient.getLock(SHOPPING_CART_LOCK + cartId);
        lock.lock();
        try {
            ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                    .eq(ShoppingCartDO::getId, cartId)
                    .one();
            if (shoppingCartDO == null){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
            }
            if (!shoppingCartDO.getUserId().equals(userId)){
                throw new BusinessException(ResultCodeEnum.FORBIDDEN);
            }
            shoppingCartDO.setCount(count);
            boolean update = this.updateById(shoppingCartDO);
            if (!update){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_COUNT_UPDATE_FAIL);
            }
        } catch (BusinessException e) {
            throw e;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 删除购物车信息
     * @param cartId
     */
    @Override
    public void deleteShoppingCart(Long cartId) {
        Long userId = ContextUtil.getUserId();
        ShoppingCartDO shoppingCartDO = this.lambdaQuery()
                .eq(ShoppingCartDO::getId, cartId)
                .one();
        if (shoppingCartDO == null){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_NOT_EXIST);
        }
        if (!shoppingCartDO.getUserId().equals(userId)){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        boolean delete = this.removeById(shoppingCartDO);
        if (!delete){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_DELETE_FAIL);
        }
    }

    /**
     * 清空购物车
     */
    @Override
    public void clearCart() {
        Long userId = ContextUtil.getUserId();
        this.lambdaUpdate()
                .eq(ShoppingCartDO::getUserId, userId)
                .remove();
    }

    /**
     * 获取购物车列表
     * @return
     */
    @Override
    public List<ShoppingCartRespVO> listCart() {
        Long userId = ContextUtil.getUserId();
        List<ShoppingCartDO> shoppingCarts = this.lambdaQuery()
                .eq(ShoppingCartDO::getUserId, userId)
                .list();
        return BeanUtil.copyToList(shoppingCarts, ShoppingCartRespVO.class);
    }

    /**
     * 购物车选中金额统计
     * @return
     */
    @Override
    public BigDecimal summaryCart() {
        Long userId = ContextUtil.getUserId();
        return shoppingCartMapper.summaryCart(userId);
    }
}
