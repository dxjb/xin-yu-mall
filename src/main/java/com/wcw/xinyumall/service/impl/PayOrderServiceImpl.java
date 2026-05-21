package com.wcw.xinyumall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.message.MockPayMessage;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.entity.OrderDO;
import com.wcw.xinyumall.entity.PayOrderDO;
import com.wcw.xinyumall.mapper.PayOrderMapper;
import com.wcw.xinyumall.service.OrderService;
import com.wcw.xinyumall.service.OrderTaskService;
import com.wcw.xinyumall.service.PayOrderService;
import com.wcw.xinyumall.vo.app.request.OrderPayReqVO;
import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.LocalTransactionState;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.client.producer.TransactionSendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.wcw.xinyumall.common.constants.RedisConstsants.ORDER_CALLBACK_LOCK;
import static com.wcw.xinyumall.common.constants.RedisConstsants.ORDER_PAY_LOCK;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.MOCK_PAY_TAG;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.ORDER_TOPIC;

@Service
@Slf4j
public class PayOrderServiceImpl extends ServiceImpl<PayOrderMapper, PayOrderDO> implements PayOrderService {

    @Resource
    private OrderService orderServiceImpl;
    @Resource
    private OrderTaskService orderTaskServiceImpl;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public String payOrder(String orderNo, OrderPayReqVO reqVO) {
        RLock lock = redissonClient.getLock(ORDER_PAY_LOCK + orderNo);
        boolean result = false;
        try {
            result = lock.tryLock();
            if (!result) {
                throw new BusinessException(ResultCodeEnum.ORDER_PAY_REPEAT);
            }
            OrderDO orderDO = orderServiceImpl.lambdaQuery()
                    .eq(OrderDO::getOrderNo, orderNo)
                    .one();
            if (orderDO == null || orderDO.getDeleted() == 1) {
                throw new BusinessException(ResultCodeEnum.ORDER_NOT_EXIST);
            }
            if (!orderDO.getUserId().equals(ContextUtil.getUserId())) {
                throw new BusinessException(ResultCodeEnum.FORBIDDEN);
            }
            if (orderDO.getOrderStatus() != 0) {
                throw new BusinessException(ResultCodeEnum.ORDER_PAY_REPEAT);
            }
            if (orderDO.getExpireTime().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ResultCodeEnum.ORDER_EXPIRED);
            }
            PayOrderDO payOrderDO = new PayOrderDO();
            payOrderDO.setPayNo(IdUtil.getSnowflakeNextIdStr());
            payOrderDO.setOrderNo(orderNo);
            payOrderDO.setUserId(orderDO.getUserId());
            payOrderDO.setAmount(orderDO.getPayAmount());
            payOrderDO.setStatus(1);
            payOrderDO.setPayType(reqVO.getPayType());
            TransactionSendResult sendResult = rocketMQTemplate.sendMessageInTransaction(
                    ORDER_TOPIC + ':' + MOCK_PAY_TAG,
                    buildMockPayMessage(payOrderDO),
                    payOrderDO
            );
            if (sendResult == null || sendResult.getSendStatus() != SendStatus.SEND_OK
                    || sendResult.getLocalTransactionState() != LocalTransactionState.COMMIT_MESSAGE) {
                throw new BusinessException(ResultCodeEnum.ORDER_PAY_FAIL);
            }
            return payOrderDO.getPayNo();
        } catch (Exception e) {
            log.warn("支付失败!", e);
            throw e;
        } finally {
            if (result) {
                lock.unlock();
            }
        }
    }

    @Override
    public String payCallback(PayCallbackReqVO reqVO) {
        PayOrderDO payOrderDO = this.lambdaQuery()
                .eq(PayOrderDO::getPayNo, reqVO.getPayNo())
                .one();
        if (!"mySign".equals(reqVO.getSign())) {
            return "fail";
        }
        if (payOrderDO == null) {
            return "fail";
        }
        if (payOrderDO.getAmount().compareTo(reqVO.getAmount()) != 0) {
            return "fail";
        }
        if (reqVO.getStatus() != 1) {
            this.lambdaUpdate()
                    .eq(PayOrderDO::getId, payOrderDO.getId())
                    .ne(PayOrderDO::getStatus,2)
                    .ne(PayOrderDO::getStatus,4)
                    .set(PayOrderDO::getStatus, 3)
                    .update();
            return "fail";
        }
        OrderDO orderDO = orderServiceImpl.lambdaQuery()
                .eq(OrderDO::getOrderNo, payOrderDO.getOrderNo())
                .one();
        if (orderDO == null || orderDO.getDeleted() == 1) {
            return "fail";
        }
        if (orderDO.getPayAmount().compareTo(reqVO.getAmount()) != 0) {
            return "fail";
        }
        RLock lock = redissonClient.getLock(ORDER_CALLBACK_LOCK + orderDO.getOrderNo());
        try {
            lock.lock();
            PayOrderDO payOrder = this.lambdaQuery()
                    .eq(PayOrderDO::getId, payOrderDO.getId())
                    .one();
            if (payOrder.getStatus() == 2 || payOrder.getStatus() == 4) {
                return "success";
            }
            OrderDO order = orderServiceImpl.lambdaQuery()
                    .eq(OrderDO::getId, orderDO.getId())
                    .one();
            if (order.getOrderStatus() != 0) {
                orderTaskServiceImpl.payRepeatRefund(orderDO.getOrderNo(), payOrderDO.getPayNo());
                log.warn("订单{}已被支付, 退款支付单{}, 退款金额{}", orderDO.getOrderNo(), payOrderDO.getPayNo(), reqVO.getAmount());
                return "success";
            }
            if (order.getExpireTime().isBefore(LocalDateTime.now())) {
                orderTaskServiceImpl.payRepeatRefund(orderDO.getOrderNo(), payOrderDO.getPayNo());
                log.warn("订单{}已过期, 退款支付单{}, 退款金额{}", orderDO.getOrderNo(), payOrderDO.getPayNo(), reqVO.getAmount());
                return "success";
            }
            orderTaskServiceImpl.paySuccessUpdateOrder(reqVO, orderDO.getId(), payOrderDO.getId(), payOrderDO.getPayType());
            return "success";
        } catch (Exception e) {
            log.warn("支付回调失败!", e);
            throw e;
        } finally {
            lock.unlock();
        }
    }

    private Message<MockPayMessage> buildMockPayMessage(PayOrderDO payOrderDO) {
        MockPayMessage message = new MockPayMessage(
                payOrderDO.getPayNo(),
                payOrderDO.getAmount(),
                "http://localhost:8090/app/payOrder/callback",
                "mySign"
        );
        return MessageBuilder
                .withPayload(message)
                .setHeader(RocketMQHeaders.KEYS, payOrderDO.getPayNo())
                .build();
    }
}
