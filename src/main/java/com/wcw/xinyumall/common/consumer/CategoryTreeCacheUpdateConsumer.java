package com.wcw.xinyumall.common.consumer;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.CategoryDO;
import com.wcw.xinyumall.mapper.CategoryMapper;
import com.wcw.xinyumall.vo.admin.response.CategoryTreeRespVO;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_TREE_CACHE_KEY;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Component
@RocketMQMessageListener(
        topic = CATEGORY_TOPIC,
        consumerGroup = CATEGORY_TREE_CACHE_UPDATE_GROUP,
        selectorExpression = CATEGORY_TREE_CACHE_UPDATE_TAG,
        consumeThreadNumber = 1,
        maxReconsumeTimes = 3
)
public class CategoryTreeCacheUpdateConsumer implements RocketMQListener< String> {

    @Resource
    private CategoryMapper categoryMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private CacheManager cacheManager;

    @Override
    public void onMessage(String message) {
        try {
            LambdaQueryWrapper<CategoryDO> treeWrapper = new LambdaQueryWrapper<CategoryDO>()
                    .eq(CategoryDO::getDeleted, 0)
                    .ne(CategoryDO::getId, 0)
                    .orderByAsc(CategoryDO::getSort);
            List<CategoryDO> list = categoryMapper.selectList(treeWrapper);
            Map<Long, CategoryTreeRespVO> map = new HashMap<>();
            for(CategoryDO categoryDO : list){
                CategoryTreeRespVO categoryTreeRespVO = BeanUtil.copyProperties(categoryDO, CategoryTreeRespVO.class);
                map.put(categoryDO.getId(), categoryTreeRespVO);
            }
            List<CategoryTreeRespVO> categoryTree = new ArrayList<>();
            for(CategoryDO categoryDO : list){
                if(categoryDO.getParentId()==0){
                    categoryTree.add(map.get(categoryDO.getId()));
                }
                else{
                    CategoryTreeRespVO parent = map.get(categoryDO.getParentId());
                    if(parent!=null){
                        parent.getChildren().add(map.get(categoryDO.getId()));
                    }
                }
            }
            if (categoryTree.isEmpty()){
                throw new RuntimeException("分类树为空");
            }
            RedisData<List<CategoryTreeRespVO>> tree = new RedisData<>();
            tree.setData(categoryTree);
            int expire = REDIS_CATEGORY_TREE_CACHE_TIME + new Random().nextInt(10);
            tree.setExpireTime(LocalDateTime.now().plusMinutes(expire));
            redisUtil.set(REDIS_CATEGORY_TREE_CACHE, tree);
            Cache cache = cacheManager.getCache(CATEGORY_CACHE);
            if (cache!=null){
                cache.put(CATEGORY_TREE_CACHE_KEY, categoryTree);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } finally {
            redisUtil.delete(CATEGORY_TREE_CACHE_LOCK);
        }
    }
}
