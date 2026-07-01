package com.wcw.xinyumall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.*;
import com.wcw.xinyumall.mapper.*;
import com.wcw.xinyumall.service.OrderTaskService;
import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK;
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK_TIME;
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK_TIME_UNIT;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Service
@Slf4j
public class OrderTaskServiceImpl implements OrderTaskService {

    @Resource
    private OrderItemServiceImpl orderItemServiceImpl;
    @Resource
    private RocketMQTemplate rocketMQTemplate;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private StockReleaseLogMapper stockReleaseLogMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private PayOrderMapper payOrderMapper;
    @Resource
    private OrderRefundLogMapper orderRefundLogMapper;
    @Resource
    private ProductStockLogMapper productStockLogMapper;
    @Autowired
    private RedissonClient redissonClient;

    /**
     * 超时取消订单
     * @param orderNo 订单编号
     */
    @Override
    @Transactional
    public void cancelTimeoutOrder(String orderNo) {
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(OrderDO::getOrderNo, orderNo)
                .eq(OrderDO::getDeleted, 0)
                .eq(OrderDO::getOrderStatus, 0);
        OrderDO orderDO = orderMapper.selectOne(queryWrapper);
        if (orderDO == null){
            return;
        }
        List<OrderItemDO> orderItemDOS = orderItemServiceImpl.lambdaQuery()
                .eq(OrderItemDO::getOrderId, orderDO.getId())
                .eq(OrderItemDO::getDeleted, 0)
                .list();
        List<String> keys = new ArrayList<>();
        List<String> args = new ArrayList<>();
        List<Long> productIds = new ArrayList<>();
        for(OrderItemDO orderItemDO : orderItemDOS){
            keys.add(PRODUCT_STOCK+orderItemDO.getProductId());
            args.add(orderItemDO.getProductCount().toString());
            productIds.add(orderItemDO.getProductId());
        }
        List<RLock> stockRebuildLocks = lockStockRebuildReadLocks(productIds);
        try {
            LambdaUpdateWrapper<OrderDO> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper
                    .eq(OrderDO::getOrderNo, orderNo)
                    .eq(OrderDO::getOrderStatus, 0)
                    .le(OrderDO::getExpireTime, LocalDateTime.now())
                    .set(OrderDO::getOrderStatus, 4);
            int update = orderMapper.update(updateWrapper);
            if (update==0){
                throw new RuntimeException("订单超时取消失败");
            }
            //回退扣除的库存
            String releaseNo = IdUtil.getSnowflakeNextIdStr();
            stockRelease(productIds,args,releaseNo,orderNo);
            redisStockCompensate(keys,args);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } finally {
            unlockReverse(stockRebuildLocks);
        }
    }

    /**
     * redis库存补偿
     * @param keys 库存key
     * @param args 库存数量
     */
    private List<RLock> lockStockRebuildReadLocks(List<Long> productIds) {
        List<RLock> locks = new ArrayList<>();
        List<Long> sortedProductIds = productIds.stream()
                .distinct()
                .sorted()
                .toList();
        try {
            for (Long productId : sortedProductIds) {
                RLock lock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + productId).readLock();
                lock.lock();
                locks.add(lock);
            }
            return locks;
        } catch (RuntimeException e) {
            unlockReverse(locks);
            throw e;
        }
    }

    private void unlockReverse(List<RLock> locks) {
        for (int i = locks.size() - 1; i >= 0; i--) {
            locks.get(i).unlock();
        }
    }

    private void redisStockCompensate(List<String> keys, List<String> args){
        DefaultRedisScript<Long> compensate = new DefaultRedisScript<>();
        compensate.setScriptText(
                """
                    for i = 1, #KEYS do
                    redis.call('incrby', KEYS[i], ARGV[i])
                    end
                    """
        );
        redisUtil.lua(compensate, keys, args);
    }

    /**
     * 释放库存
     * @param productIds 商品id
     * @param counts  数量
     * @param releaseNo 释放流水号
     */
    private void stockRelease(List<Long> productIds,List<String> counts, String releaseNo,String orderNo){
        StockTaskMessage stockTaskMessage = new StockTaskMessage(productIds,counts,releaseNo);
        StockReleaseLogDO stockReleaseLogDO = new StockReleaseLogDO();
        stockReleaseLogDO.setReleaseNo(releaseNo);
        stockReleaseLogDO.setStatus(0);
        stockReleaseLogDO.setTryCount(0);
        stockReleaseLogDO.setMessageBody(JSON.toJSONString(stockTaskMessage));
        stockReleaseLogDO.setOrderNo(orderNo);
        //插入扣库存流水日志
        int result = stockReleaseLogMapper.insert(stockReleaseLogDO);
        if (result==0){
            throw new BusinessException(ResultCodeEnum.ORDER_CANCEL_FAIL);
        }
        for(int i = 0; i < productIds.size(); i++) {
            ProductStockLogDO productStockLogDO = new ProductStockLogDO();
            productStockLogDO.setSerialNo(releaseNo);
            productStockLogDO.setProductId(Long.valueOf(productIds.get(i)));
            productStockLogDO.setCount(Integer.valueOf(counts.get(i)));
            productStockLogDO.setStatus(0);
            //插入商品库存日志
            int insert = productStockLogMapper.insert(productStockLogDO);
            if (insert == 0) {
                throw new BusinessException(ResultCodeEnum.ORDER_CANCEL_FAIL);
            }
        }
        try {
            //保存释放库存上下文信息
            redisUtil.set(TASK_PRODUCT_STOCK+releaseNo, stockTaskMessage,TASK_PRODUCT_STOCK_TIME,TASK_PRODUCT_STOCK_TIME_UNIT);
            //发送mq消息
            rocketMQTemplate.syncSend(
                    INVENTORY_TOPIC+':'+STOCK_RELEASE_TAG,
                    MessageBuilder
                            .withPayload(stockTaskMessage)
                            .setHeader(RocketMQHeaders.KEYS,
                                    stockTaskMessage.getSerialNo())
                            .build(),
                    5000
            );
        } catch (Exception e) {
            log.warn("库存释放任务{}发送失败!",stockTaskMessage.getSerialNo(),e);
        }
    }


    /**
     * 支付成功更新订单
     * @param reqVO
     * @param orderId
     * @param payOrderId
     * @param payType
     */
    @Override
    @Transactional
    public void paySuccessUpdateOrder(PayCallbackReqVO reqVO,Long orderId,Long payOrderId,Integer payType){
        LambdaUpdateWrapper<OrderDO> orderUpdateWrapper = new LambdaUpdateWrapper<>();
        orderUpdateWrapper
                .eq(OrderDO::getId, orderId)
                .eq(OrderDO::getOrderStatus,0)
                .eq(OrderDO::getDeleted,0)
                .gt(OrderDO::getExpireTime,LocalDateTime.now())
                .set(OrderDO::getOrderStatus, 1)
                .set(OrderDO::getPayTime, reqVO.getPayTime())
                .set(OrderDO::getPayType, payType);
        int orderUpdate = orderMapper.update(orderUpdateWrapper);
        LambdaUpdateWrapper<PayOrderDO> payOrderUpdateWrapper = new LambdaUpdateWrapper<>();
        payOrderUpdateWrapper
                .eq(PayOrderDO::getId, payOrderId)
                .ne(PayOrderDO::getStatus,2)
                .set(PayOrderDO::getStatus, 2)
                .set(PayOrderDO::getThirdTradeNo, reqVO.getTradeNo())
                .set(PayOrderDO::getPayTime, reqVO.getPayTime());
        int payOrderUpdate = payOrderMapper.update(payOrderUpdateWrapper);
        if (orderUpdate==0||payOrderUpdate==0){
            throw new BusinessException(ResultCodeEnum.ORDER_PAY_FAIL);
        }
    }

    /**
     * 支付重复退款
     * @param orderNo
     * @param payOrderNo
     */
    @Override
    @Transactional
    public void payRepeatRefund(String orderNo,String payOrderNo){
        LambdaQueryWrapper<OrderDO> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper
                .eq(OrderDO::getOrderNo, orderNo);
        OrderDO order = orderMapper.selectOne(orderWrapper);
        if (order==null||order.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_EXIST);
        }
        if (order.getOrderStatus()==0 && order.getExpireTime().isAfter(LocalDateTime.now())){
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_PAID);
        }
        LambdaUpdateWrapper<PayOrderDO> payOrderWrapper = new LambdaUpdateWrapper<>();
        payOrderWrapper
                .eq(PayOrderDO::getPayNo, payOrderNo)
                .ne(PayOrderDO::getStatus, 2)
                .ne(PayOrderDO::getStatus, 4)
                .set(PayOrderDO::getStatus, 4);
        int update = payOrderMapper.update(payOrderWrapper);
        if (update==0){
            throw new BusinessException(ResultCodeEnum.ORDER_REFUND_FAIL);
        }
        OrderRefundLogDO orderRefundLogDO = new OrderRefundLogDO();
        orderRefundLogDO.setOrderNo(orderNo);
        orderRefundLogDO.setPayOrderNo(payOrderNo);
        orderRefundLogDO.setStatus(0);
        orderRefundLogDO.setRefundAmount(order.getPayAmount());
        int result = orderRefundLogMapper.insert(orderRefundLogDO);
        if (result==0){
            throw new BusinessException(ResultCodeEnum.ORDER_REFUND_FAIL);
        }
    }
}
