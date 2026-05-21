package com.wcw.xinyumall.common.transaction;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.entity.PayOrderDO;
import com.wcw.xinyumall.mapper.PayOrderMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@Slf4j
@RocketMQTransactionListener
public class PayOrderTransactionListener implements RocketMQLocalTransactionListener {

    @Resource
    private PayOrderMapper payOrderMapper;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {
        if (!(arg instanceof PayOrderDO payOrderDO)) {
            log.warn("支付事务消息本地参数异常, arg={}", arg);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
        try {
            Boolean saved = transactionTemplate.execute(status -> payOrderMapper.insert(payOrderDO) == 1);
            return Boolean.TRUE.equals(saved)
                    ? RocketMQLocalTransactionState.COMMIT
                    : RocketMQLocalTransactionState.ROLLBACK;
        } catch (Exception e) {
            log.warn("支付事务消息本地事务执行失败, payNo={}", payOrderDO.getPayNo(), e);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {
        String payNo = msg.getHeaders().get(RocketMQHeaders.KEYS, String.class);
        if (payNo == null) {
            log.warn("支付事务消息回查缺少payNo");
            return RocketMQLocalTransactionState.UNKNOWN;
        }
        try {
            Long count = payOrderMapper.selectCount(new LambdaQueryWrapper<PayOrderDO>()
                    .eq(PayOrderDO::getPayNo, payNo));
            return count != null && count > 0
                    ? RocketMQLocalTransactionState.COMMIT
                    : RocketMQLocalTransactionState.ROLLBACK;
        } catch (Exception e) {
            log.warn("支付事务消息回查失败, payNo={}", payNo, e);
            return RocketMQLocalTransactionState.UNKNOWN;
        }
    }
}
