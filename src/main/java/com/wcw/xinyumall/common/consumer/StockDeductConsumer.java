package com.wcw.xinyumall.common.consumer;

import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.entity.StockDeductLogDO;
import com.wcw.xinyumall.mapper.StockDeductLogMapper;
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
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_DEDUCT_GROUP;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_DEDUCT_TAG;

@Component
@RocketMQMessageListener(
        topic = INVENTORY_TOPIC,
        consumerGroup = STOCK_DEDUCT_GROUP,
        selectorExpression = STOCK_DEDUCT_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 5
)
public class StockDeductConsumer implements RocketMQListener<StockTaskMessage> {

    @Resource
    private StockDeductLogMapper stockDeductLogMapper;
    @Resource
    private StockTaskService stockTaskServiceImpl;
    @Resource
    private RedissonClient redissonClient;

    @Override
    public void onMessage(StockTaskMessage msg) {
        String deductNo = msg.getSerialNo();
        StockDeductLogDO deductLog = stockDeductLogMapper.selectDO(deductNo);
        if (deductLog == null || deductLog.getStatus() !=0) {
            return;
        }

        RLock lock = redissonClient.getLock(STOCK_UPDATE_TASK_LOCK + deductLog.getDeductNo());
        lock.lock();
        try {
            Integer lockResult = stockDeductLogMapper.deductLock(deductNo);
            if (lockResult == 0) {
                throw new RuntimeException("库存扣减失败");
            }
            List<Long> productIds = msg.getProductIds();
            List<String> counts = msg.getCounts();
            stockTaskServiceImpl.deductStock(productIds, counts, deductNo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
}
