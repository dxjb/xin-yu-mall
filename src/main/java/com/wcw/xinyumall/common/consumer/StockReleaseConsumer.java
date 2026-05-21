package com.wcw.xinyumall.common.consumer;

import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.entity.StockReleaseLogDO;
import com.wcw.xinyumall.mapper.StockReleaseLogMapper;
import com.wcw.xinyumall.service.StockTaskService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.STOCK_UPDATE_TASK_LOCK;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.INVENTORY_TOPIC;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_RELEASE_GROUP;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_RELEASE_TAG;

@Component
@RocketMQMessageListener(
        topic = INVENTORY_TOPIC,
        consumerGroup = STOCK_RELEASE_GROUP,
        selectorExpression = STOCK_RELEASE_TAG,
        consumeThreadNumber = 10,
        maxReconsumeTimes = 5
)
public class StockReleaseConsumer implements RocketMQListener<StockTaskMessage> {

    @Resource
    private StockReleaseLogMapper stockReleaseLogMapper;
    @Resource
    private StockTaskService stockTaskServiceImpl;
    @Resource
    private RedissonClient redissonClient;

    @Override
    public void onMessage(StockTaskMessage msg) {
        String releaseNo = msg.getSerialNo();
        StockReleaseLogDO releaseLog = stockReleaseLogMapper.selectDO(releaseNo);
        if (releaseLog == null || releaseLog.getStatus() == 1 || releaseLog.getStatus() == 2) {
            return;
        }
        RLock lock = redissonClient.getLock(STOCK_UPDATE_TASK_LOCK + releaseLog.getReleaseNo());
        lock.lock();
        try {
            Integer lockResult = stockReleaseLogMapper.releaseLock(releaseNo);
            if (lockResult == 0) {
                return;
            }
            if (stockTaskServiceImpl.releaseOffsetDeduct(releaseLog.getOrderNo(), releaseNo,msg.getProductIds().size())) {
                return;
            }
            List<Long> productIds = msg.getProductIds();
            List<String> counts = msg.getCounts();
            stockTaskServiceImpl.releaseStock(productIds, counts, releaseNo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
}
