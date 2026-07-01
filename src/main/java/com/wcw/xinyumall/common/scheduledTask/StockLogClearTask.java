package com.wcw.xinyumall.common.scheduledTask;

import com.wcw.xinyumall.mapper.ProductStockLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.wcw.xinyumall.common.constants.RedisConstsants.SCHEDULE_TASK_LOCK;

@Component
@Slf4j
public class StockLogClearTask {

    @Resource
    ProductStockLogMapper productStockLogMapper;

    @Scheduled(fixedRate = 1000*60*60*24)
    public void clearStockLog(){
        log.info("开始清理库存日志");
        productStockLogMapper.clearSuccessLog(LocalDateTime.now().minusDays(1));
    }
}
