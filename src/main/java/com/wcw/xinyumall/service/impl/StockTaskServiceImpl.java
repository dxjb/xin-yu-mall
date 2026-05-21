package com.wcw.xinyumall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.entity.ProductStockLogDO;
import com.wcw.xinyumall.entity.StockDeductLogDO;
import com.wcw.xinyumall.mapper.ProductMapper;
import com.wcw.xinyumall.mapper.ProductStockLogMapper;
import com.wcw.xinyumall.mapper.StockDeductLogMapper;
import com.wcw.xinyumall.mapper.StockReleaseLogMapper;
import com.wcw.xinyumall.service.StockTaskService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.STOCK_UPDATE_TASK_LOCK;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.INVENTORY_TOPIC;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_DEDUCT_TAG;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.STOCK_RELEASE_TAG;

@Service
public class StockTaskServiceImpl implements StockTaskService {

    @Resource
    private RocketMQTemplate rocketMQTemplate;
    @Resource
    private StockDeductLogMapper stockDeductLogMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private StockReleaseLogMapper stockReleaseLogMapper;
    @Resource
    private ProductStockLogMapper productStockLogMapper;
    @Resource
    RedissonClient redissonClient;

    @Override
    public void resendDeduction(StockTaskMessage msg) {
        rocketMQTemplate.syncSend(
                INVENTORY_TOPIC + ':' + STOCK_DEDUCT_TAG,
                MessageBuilder
                        .withPayload(msg)
                        .setHeader(RocketMQHeaders.KEYS, msg.getSerialNo())
                        .build()
        );
    }

    @Override
    public void resendRelease(StockTaskMessage msg) {
        rocketMQTemplate.syncSend(
                INVENTORY_TOPIC + ':' + STOCK_RELEASE_TAG,
                MessageBuilder
                        .withPayload(msg)
                        .setHeader(RocketMQHeaders.KEYS, msg.getSerialNo())
                        .build()
        );
    }

    @Transactional
    @Override
    public void deductStock(List<Long> productIds, List<String> counts, String deductNo) {
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            Integer count = Integer.valueOf(counts.get(i));
            boolean result = productMapper.deductStock(productId, count);
            if (!result) {
                throw new RuntimeException("扣减库存失败");
            }
        }
        Integer result = stockDeductLogMapper.deductSuccess(deductNo);
        if (result != 1) {
            throw new RuntimeException("扣减库存失败");
        }
        LambdaUpdateWrapper<ProductStockLogDO> updateWrapper = new LambdaUpdateWrapper<ProductStockLogDO>()
                .eq(ProductStockLogDO::getSerialNo, deductNo)
                .eq(ProductStockLogDO::getStatus, 0)
                .set(ProductStockLogDO::getStatus, 1);
        Integer update = productStockLogMapper.update(updateWrapper);
        if (update<productIds.size()) {
            throw new RuntimeException("扣减库存失败");
        }
    }

    @Transactional
    @Override
    public void releaseStock(List<Long> productIds, List<String> counts, String releaseNo) {
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            Integer count = Integer.valueOf(counts.get(i));
            boolean result = productMapper.releaseStock(productId, count);
            if (!result) {
                throw new RuntimeException("释放库存失败");
            }
        }
        Integer result = stockReleaseLogMapper.releaseSuccess(releaseNo);
        if (result != 1) {
            throw new RuntimeException("释放库存失败");
        }
        LambdaUpdateWrapper<ProductStockLogDO> updateWrapper = new LambdaUpdateWrapper<ProductStockLogDO>()
                .eq(ProductStockLogDO::getSerialNo, releaseNo)
                .eq(ProductStockLogDO::getStatus, 0)
                .set(ProductStockLogDO::getStatus, 1);
        Integer update = productStockLogMapper.update(updateWrapper);
        if (update<productIds.size()) {
            throw new RuntimeException("释放库存失败");
        }
    }

    /**
     * 释放库存抵消扣减库存
     * @param releaseNo
     */
    @Override
    @Transactional
    public boolean releaseOffsetDeduct(String orderNo, String releaseNo,Integer size) {
        LambdaQueryWrapper<StockDeductLogDO> deductWrapper = new LambdaQueryWrapper<>();
        deductWrapper.eq(StockDeductLogDO::getOrderNo, orderNo);
        StockDeductLogDO deductLog = stockDeductLogMapper.selectOne(deductWrapper);
        if (deductLog == null || deductLog.getStatus() == 1 || deductLog.getStatus() == 2) {
            return false;
        }
        RLock lock = redissonClient.getLock(STOCK_UPDATE_TASK_LOCK + deductLog.getDeductNo());
        lock.lock();
        try {
            Integer deductLock = stockDeductLogMapper.deductLock(deductLog.getDeductNo());
            if (deductLock == 0) {
                return false;
            }
            Integer deduct = stockDeductLogMapper.deductSuccess(deductLog.getDeductNo());
            Integer release = stockReleaseLogMapper.releaseSuccess(releaseNo);
            if (deduct == 0 || release == 0) {
                throw new RuntimeException("库存流水平账失败");
            }
            LambdaUpdateWrapper<ProductStockLogDO> releaseUpdateWrapper = new LambdaUpdateWrapper<ProductStockLogDO>()
                    .eq(ProductStockLogDO::getSerialNo, releaseNo)
                    .eq(ProductStockLogDO::getStatus, 0)
                    .set(ProductStockLogDO::getStatus, 1);
            Integer releaseUpdate = productStockLogMapper.update(releaseUpdateWrapper);
            LambdaUpdateWrapper<ProductStockLogDO> deductUpdateWrapper = new LambdaUpdateWrapper<ProductStockLogDO>()
                    .eq(ProductStockLogDO::getSerialNo, deductLog.getDeductNo())
                    .eq(ProductStockLogDO::getStatus, 0)
                    .set(ProductStockLogDO::getStatus, 1);
            Integer deductUpdate = productStockLogMapper.update(deductUpdateWrapper);
            if (!releaseUpdate.equals(deductUpdate) || releaseUpdate<size) {
                throw new RuntimeException("库存流水平账失败");
            }
            return true;
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 库存重建
     * @param productId
     */
    @Override
    @Transactional
    public Integer stockRebuild(Long productId){
        List<ProductStockLogDO> logDOS = productStockLogMapper.listById(productId);
        Integer sum = logDOS.stream().map(ProductStockLogDO::getCount).reduce(0, Integer::sum);
        Integer stock = productMapper.getStock(productId);
        if (stock == null){
            throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
        }
        stock=stock+sum;
        return stock;
    }
}
