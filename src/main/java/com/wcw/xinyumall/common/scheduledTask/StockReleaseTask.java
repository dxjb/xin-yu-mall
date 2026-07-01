package com.wcw.xinyumall.common.scheduledTask;

import cn.hutool.json.JSONUtil;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.mapper.StockReleaseLogMapper;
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
public class StockReleaseTask {

    @Resource
    private StockReleaseLogMapper stockReleaseLogMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private StockTaskService stockTaskServiceImpl;
    @Resource
    private RedissonClient redissonClient;

    @Scheduled(fixedDelay = 1000 * 60 * 10)
    public void retryRelease() {
        log.info("开始检查待重试的库存释放任务");
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "stockRelease");
        lock.lock();
        try {
            List<String> failNos = stockReleaseLogMapper.getFailLog(LocalDateTime.now().minusMinutes(15), 200L);
            for (String failNo : failNos) {
                StockTaskMessage msg =null;
                try {
                    stockReleaseLogMapper.restoreFailLog(failNo);
                    msg = redisUtil.get(TASK_PRODUCT_STOCK + failNo, StockTaskMessage.class);
                    if (msg == null) {
                        String json = stockReleaseLogMapper.selectMessageBodyByNo(failNo);
                        msg = JSONUtil.toBean(json, StockTaskMessage.class);
                        redisUtil.set(TASK_PRODUCT_STOCK + failNo, msg);
                    }
                    stockTaskServiceImpl.resendRelease(msg);
                } catch (Exception e) {
                    log.warn("库存释放任务{}发送失败", failNo, e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Scheduled(fixedRate = 1000 * 60 * 60 * 24 * 7)
    public void clearSuccessfulReleaseLog() {
        log.info("开始清理成功的库存释放任务");
        stockReleaseLogMapper.deleteSuccessLog(LocalDateTime.now().minusDays(7));
    }

    @Scheduled(fixedDelay = 1000 * 60 * 10)
    public void highFailure() {
        log.info("开始检查失败次数过多的库存释放任务");
        List<String> failLogs = stockReleaseLogMapper.getHighFailureLog(20L);
        RLock lock = redissonClient.getLock(SCHEDULE_TASK_LOCK + "stockManualRelease");
        lock.lock();
        try {
            for (String failLog : failLogs) {
                try {
                    Integer result = stockReleaseLogMapper.manualRelease(failLog);
                    if (result == 0) {
                        throw new RuntimeException("库存释放任务失败");
                    }
                    log.error("库存释放任务{}失败已达20次, 请及时处理", failLog);
                } catch (Exception e) {
                    log.error("库存释放任务{}失败", failLog, e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }
}
