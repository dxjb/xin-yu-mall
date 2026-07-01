package com.wcw.xinyumall.common.scheduledTask;

import cn.hutool.json.JSONUtil;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.mapper.StockDeductLogMapper;
import com.wcw.xinyumall.service.StockTaskService;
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
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK;

@Component
@Slf4j
public class StockDeductTask {

    @Resource
    private StockDeductLogMapper stockDeductLogMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private StockTaskService stockTaskServiceImpl;
    @Resource
    private RedissonClient redissonClient;

    @Scheduled(fixedDelay = 1000 * 60 * 15)
    public void retryDeduct() {
        log.info("开始检查待重试的库存扣减任务");
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "stockDeduct");
        lock.lock();
        try {
            List<String> failNos = stockDeductLogMapper.getFailLog(LocalDateTime.now().minusMinutes(15), 100L);
            for (String failNo : failNos) {
                StockTaskMessage msg = null;
                try {
                    Integer restore = stockDeductLogMapper.restoreFailLog(failNo);
                    if (restore == 0) {
                        throw new RuntimeException("库存扣减任务恢复失败");
                    }
                    msg = redisUtil.get(TASK_PRODUCT_STOCK + failNo, StockTaskMessage.class);
                    if (msg == null) {
                        String json = stockDeductLogMapper.selectMessageBodyByNo(failNo);
                        msg = JSONUtil.toBean(json, StockTaskMessage.class);
                        redisUtil.set(TASK_PRODUCT_STOCK + failNo, msg);
                    }
                    stockTaskServiceImpl.resendDeduction(msg);
                } catch (Exception e) {
                    log.warn("库存扣减任务{}恢复失败", failNo, e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Scheduled(fixedRate = 1000 * 60 * 60 * 24 * 7)
    public void clearSuccessfulDeductLog() {
        log.info("开始清理成功的库存扣减任务");
        stockDeductLogMapper.deleteSuccessLog(LocalDateTime.now().minusDays(7));
    }

    @Scheduled(fixedDelay = 1000 * 60 * 10)
    public void highFailure() {
        log.info("开始检查失败次数过多的库存扣减任务");
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "stockManualDeduct");
        lock.lock();
        try {
            List<String> failLogs = stockDeductLogMapper.getHighFailureLog(20L);
            for (String failLog : failLogs) {
                try {
                    Integer result = stockDeductLogMapper.manualDeduct(failLog);
                    if (result == 0) {
                        throw new RuntimeException("库存扣减任务失败");
                    }
                    log.error("库存扣减任务{}失败已达20次, 请及时处理", failLog);
                } catch (Exception e) {
                    log.error("库存扣减任务{}失败", failLog, e);
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
}
