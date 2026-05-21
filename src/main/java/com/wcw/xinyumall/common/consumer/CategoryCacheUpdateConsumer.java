package com.wcw.xinyumall.common.consumer;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.CategoryDO;
import com.wcw.xinyumall.mapper.CategoryMapper;
import com.wcw.xinyumall.vo.admin.response.CategoryRespVO;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_CACHE_KEY;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Component
@RocketMQMessageListener(
        topic = CATEGORY_TOPIC,
        consumerGroup = CATEGORY_CACHE_UPDATE_GROUP,
        selectorExpression = CATEGORY_CACHE_UPDATE_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 3
)
public class CategoryCacheUpdateConsumer implements RocketMQListener<Long> {

    @Resource
    private CategoryMapper categoryMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private CacheManager cacheManager;

    @Override
    public void onMessage(Long categoryId) {
        try {
            LambdaQueryWrapper<CategoryDO> queryWrapper = new LambdaQueryWrapper<CategoryDO>().eq(CategoryDO::getId, categoryId);
            CategoryDO categoryDO = categoryMapper.selectOne(queryWrapper);
            if (categoryDO == null || categoryDO.getDeleted()==1){
                RedisData<CategoryRespVO> redisData = new RedisData<>();
                redisData.setData(null);
                redisData.setExpireTime(LocalDateTime.now().plusMinutes(5));
                redisUtil.set(REDIS_CATEGORY_CACHE+categoryId, redisData);
                return;
            }
            CategoryRespVO categoryRespVO = BeanUtil.copyProperties(categoryDO, CategoryRespVO.class);
            RedisData<CategoryRespVO> redisData = new RedisData<>();
            redisData.setData(categoryRespVO);
            int expire = REDIS_CATEGORY_CACHE_TIME + new Random().nextInt(10);
            redisData.setExpireTime(LocalDateTime.now().plusMinutes(expire));
            redisUtil.set(REDIS_CATEGORY_CACHE+categoryId, redisData);
            Cache cache = cacheManager.getCache(CATEGORY_CACHE);
            if (cache!=null){
                cache.put(CATEGORY_CACHE_KEY+categoryId, categoryRespVO);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            redisUtil.delete(CATEGORY_CACHE_LOCK+categoryId);
        }
    }
}
