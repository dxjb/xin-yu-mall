package com.wcw.xinyumall.common.scheduledTask;

import com.wcw.xinyumall.mapper.OrderMapper;
import com.wcw.xinyumall.service.OrderTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.SCHEDULE_TASK_LOCK;

@Component
@Slf4j
public class ExpireCancelTask {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderTaskService orderTaskService;
    @Resource
    private RedissonClient redissonClient;

    @Scheduled(fixedDelay = 1000*60*60)
    public void cancelOrder(){
        log.info("开始执行订单超时自动取消任务兜底");
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "cancelTimeoutOrder");
        lock.lock();
        try {
            List<String> orderNos =orderMapper.getExpireOrder(LocalDateTime.now(),120);
            for (String orderNo : orderNos){
                try{
                    orderTaskService.cancelTimeoutOrder(orderNo);
                }catch (Exception e){
                    log.error("订单取消任务执行异常，订单编号：{}",orderNo,e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
        log.info("订单取消任务执行完成");
    }
}
