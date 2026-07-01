package com.wcw.xinyumall.common.scheduledTask;

import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.mapper.ProductMapper;
import com.wcw.xinyumall.mapper.ProductStockLogMapper;
import com.wcw.xinyumall.service.StockTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wcw.xinyumall.common.constants.RedisConstsants.*;

@Component
@Slf4j
public class RedisStockCheckTask {

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private StockTaskService stockTaskServiceImpl;

    @Scheduled(cron = "0 0 3 * * ? ")
    public void checkStock(){
        log.info("开始执行redis库存校验任务");
        while(true){
            try {
                RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "checkStock");
                lock.lock();
                Integer cursor = null;
                try {
                    boolean result = redisUtil.hasKey(REDIS_STOCK_REBUILD_CURSOR);
                    if (!result){
                        redisUtil.set(REDIS_STOCK_REBUILD_CURSOR,-100,15, TimeUnit.HOURS);
                    }
                    cursor = redisUtil.get(REDIS_STOCK_REBUILD_CURSOR,Integer.class);
                    redisUtil.increment(REDIS_STOCK_REBUILD_CURSOR,100);
                }catch (Exception e){
                    log.warn("库存校验任务异常");
                }finally {
                    lock.unlock();
                }
                if (cursor == null){
                    continue;
                }
                List<Long> ids = productMapper.getIds(cursor, 100);
                if (ids.isEmpty()){
                    break;
                }
                for (Long id : ids){
                    RLock rLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + id).writeLock();
                    rLock.lock();
                    try {
                        Integer productLock = stockTaskServiceImpl.stockRebuild(id);
                        redisUtil.set(PRODUCT_STOCK+id,productLock);
                    } catch (Exception e) {
                        log.warn("商品{}库存缓存校验失败",id);
                        throw new RuntimeException(e);
                    } finally {
                        rLock.unlock();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
