package com.wcw.xinyumall.common.scheduledTask;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.entity.OrderRefundLogDO;
import com.wcw.xinyumall.mapper.OrderRefundLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.SCHEDULE_TASK_LOCK;


@Component
@Slf4j
public class PayRepeatRefundTask {

    @Resource
    private OrderRefundLogMapper orderRefundLogMapper;
    @Resource
    private RedissonClient redissonClient;

    @Scheduled(fixedDelay = 1000*60*5)
    public void payRepeatRefund(){
        log.info("开始执行订单支付重复退款任务");
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "payRepeatRefund");
        lock.lock();
        try {
            List<OrderRefundLogDO> orderRefundLogDOS = orderRefundLogMapper.selectByStatus(0, 150);
            for (OrderRefundLogDO orderRefundLogDO : orderRefundLogDOS) {
                try {
                    //人工退款
                    LambdaUpdateWrapper<OrderRefundLogDO> wrapper = new LambdaUpdateWrapper<>();
                    wrapper
                            .eq(OrderRefundLogDO::getId, orderRefundLogDO.getId())
                            .eq(OrderRefundLogDO::getStatus, 0)
                            .set(OrderRefundLogDO::getStatus, 1);
                    int update = orderRefundLogMapper.update(wrapper);
                    if (update==0){
                        throw new RuntimeException("订单退款失败");
                    }
                    log.warn("订单{}已被支付,退款支付单{},退款金额{}",orderRefundLogDO.getOrderNo(),orderRefundLogDO.getPayOrderNo(),orderRefundLogDO.getRefundAmount());
                }catch (Exception e){
                    log.warn("订单{}支付重复退款失败!",orderRefundLogDO.getOrderNo(),e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
        log.info("订单支付重复退款任务执行完成");
    }
}
