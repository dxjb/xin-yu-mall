package com.wcw.xinyumall.common.consumer;


import com.wcw.xinyumall.mapper.OrderMapper;
import com.wcw.xinyumall.service.OrderTaskService;
import com.wcw.xinyumall.service.impl.OrderTaskServiceImpl;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Component
@RocketMQMessageListener(
        topic = ORDER_TOPIC,
        consumerGroup = ORDER_TIMEOUT_CANCEL_GROUP,
        selectorExpression = ORDER_TIMEOUT_CANCEL_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 5
)
public class ExpireCancelConsumer implements RocketMQListener<String> {

    @Resource
    private OrderTaskService orderTaskServiceImpl;

    @Override
    public void onMessage(String orderNo){
        orderTaskServiceImpl.cancelTimeoutOrder(orderNo);
    }
}
