package com.wcw.xinyumall.common.consumer;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.CategoryDO;
import com.wcw.xinyumall.mapper.CategoryMapper;
import com.wcw.xinyumall.vo.app.response.ChildrenCategoryRespVO;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.CHILDREN_CATEGORY_CACHE_KEY;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Component
@RocketMQMessageListener(
        topic = CATEGORY_TOPIC,
        consumerGroup = CHILDREN_CATEGORY_CACHE_UPDATE_GROUP,
        selectorExpression = CHILDREN_CATEGORY_CACHE_UPDATE_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 3
)
public class ChildrenCategoryCacheUpdateConsumer implements RocketMQListener<Long> {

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
            CategoryDO categoryParentDO = categoryMapper.selectOne(queryWrapper);
            if (categoryParentDO==null||categoryParentDO.getDeleted()==1){
                throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
            }
            if (categoryParentDO.getStatus()==0){
                throw new BusinessException(ResultCodeEnum.CATEGORY_DISABLE);
            }
            LambdaQueryWrapper<CategoryDO> childrenQueryWrapper = new LambdaQueryWrapper<CategoryDO>()
                    .eq(CategoryDO::getParentId, categoryId)
                    .eq(CategoryDO::getDeleted, 0)
                    .eq(CategoryDO::getStatus, 1)
                    .ne(CategoryDO::getId, 0)
                    .orderByAsc(CategoryDO::getSort);
            List<CategoryDO> children = categoryMapper.selectList(childrenQueryWrapper);
            if (children==null || children.isEmpty()){
                //空缓存防穿透
                RedisData<List<ChildrenCategoryRespVO>> redisData = new RedisData<>();
                redisData.setData(null);
                redisData.setExpireTime(LocalDateTime.now().plusMinutes(5));
                redisUtil.set(REDIS_CHILDREN_CATEGORY_CACHE+categoryId,redisData);
                return;
            }
            RedisData<List<ChildrenCategoryRespVO>> redisData = new RedisData<>();
            redisData.setData(BeanUtil.copyToList(children, ChildrenCategoryRespVO.class));
            int expire = REDIS_CHILDREN_CATEGORY_CACHE_TIME + new Random().nextInt(10);
            redisData.setExpireTime(LocalDateTime.now().plusMinutes(expire));
            redisUtil.set(REDIS_CHILDREN_CATEGORY_CACHE + categoryId,redisData);
            Cache cache = cacheManager.getCache(CATEGORY_CACHE);
            if (cache!=null){
                cache.put(CHILDREN_CATEGORY_CACHE_KEY+categoryId,redisData.getData());
            }
        } catch (BusinessException e) {
            throw new RuntimeException(e);
        } finally {
            redisUtil.delete(CHILDREN_CATEGORY_CACHE_LOCK+categoryId);
        }
    }

}
