package com.wcw.xinyumall.common.consumer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.mapper.ProductMapper;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;


import java.time.LocalDateTime;
import java.util.Random;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.PRODUCT_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.PRODUCT_CACHE_KEY;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Component
@RocketMQMessageListener(
        topic = PRODUCT_TOPIC,
        consumerGroup = PRODUCT_CACHE_UPDATE_GROUP,
        selectorExpression = PRODUCT_CACHE_UPDATE_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 3
)
public class ProductCacheUpdateConsumer implements RocketMQListener<Long> {

    @Resource
    private ProductMapper productMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private CacheManager cacheManager;

    @Override
    public void onMessage(Long productId) {
        try {
            LambdaQueryWrapper<ProductDO> queryWrapper = new LambdaQueryWrapper<ProductDO>().eq(ProductDO::getId, productId);
            ProductDO productDO = productMapper.selectOne(queryWrapper);
            if (productDO == null || productDO.getDeleted() == 1){
                RedisData<ProductDO> redisData = new RedisData<>();
                redisData.setData(null);
                redisData.setExpireTime(LocalDateTime.now().plusMinutes(3));
                redisUtil.set(REDIS_PRODUCT_CACHE + productId,redisData);
                return;
            }
            RedisData<ProductDO> redisData = new RedisData<>();
            redisData.setData(productDO);
            int expire = REDIS_PRODUCT_CACHE_TIME + new Random().nextInt(5);
            redisData.setExpireTime(LocalDateTime.now().plusMinutes(expire));
            redisUtil.set(REDIS_PRODUCT_CACHE + productId,redisData);
            Cache cache = cacheManager.getCache(PRODUCT_CACHE);
            if (cache!=null) {
                cache.put(PRODUCT_CACHE_KEY+productId,productDO);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            redisUtil.delete(PRODUCT_CACHE_LOCK + productId);
        }
    }
}
