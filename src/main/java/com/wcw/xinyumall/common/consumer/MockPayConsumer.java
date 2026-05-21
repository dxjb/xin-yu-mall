package com.wcw.xinyumall.common.consumer;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.wcw.xinyumall.common.message.MockPayMessage;
import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.wcw.xinyumall.common.constants.RocketMQConstants.MOCK_PAY_GROUP;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.MOCK_PAY_TAG;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.ORDER_TOPIC;

@Component
@Slf4j
@RocketMQMessageListener(
        topic = ORDER_TOPIC,
        consumerGroup = MOCK_PAY_GROUP,
        selectorExpression = MOCK_PAY_TAG,
        consumeThreadNumber = 5,
        maxReconsumeTimes = 5
)
public class MockPayConsumer implements RocketMQListener<MockPayMessage> {

    @Override
    public void onMessage(MockPayMessage msg) {
        PayCallbackReqVO reqVO = new PayCallbackReqVO();
        reqVO.setPayNo(msg.getPayNo());
        reqVO.setTradeNo(IdUtil.getSnowflakeNextIdStr());
        reqVO.setStatus(1);
        reqVO.setSign(msg.getSign());
        reqVO.setAmount(msg.getAmount());
        reqVO.setPayTime(LocalDateTime.now());

        String response = HttpRequest.post(msg.getCallbackUrl())
                .contentType(ContentType.JSON.getValue())
                .body(JSON.toJSONString(reqVO))
                .timeout(5000)
                .execute()
                .body();
        if (!"success".equals(response)) {
            log.warn("模拟支付回调失败, payNo={}, response={}", msg.getPayNo(), response);
            throw new RuntimeException("模拟支付回调失败");
        }
    }
}
