package com.wcw.xinyumall.common.transaction;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.OrderCreateTransactionContext;
import com.wcw.xinyumall.entity.OrderDO;
import com.wcw.xinyumall.entity.OrderItemDO;
import com.wcw.xinyumall.entity.PayOrderDO;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.entity.ProductStockLogDO;
import com.wcw.xinyumall.entity.StockDeductLogDO;
import com.wcw.xinyumall.mapper.OrderItemMapper;
import com.wcw.xinyumall.mapper.OrderMapper;
import com.wcw.xinyumall.mapper.PayOrderMapper;
import com.wcw.xinyumall.mapper.ProductStockLogMapper;
import com.wcw.xinyumall.mapper.ShoppingCartMapper;
import com.wcw.xinyumall.mapper.StockDeductLogMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK;
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK_TIME;
import static com.wcw.xinyumall.common.constants.RedisConstsants.TASK_PRODUCT_STOCK_TIME_UNIT;

@Component
@Slf4j
@RocketMQTransactionListener
public class OrderTransactionListener implements RocketMQLocalTransactionListener {

    @Resource
    private PayOrderMapper payOrderMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private ShoppingCartMapper shoppingCartMapper;
    @Resource
    private StockDeductLogMapper stockDeductLogMapper;
    @Resource
    private ProductStockLogMapper productStockLogMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {
        if (arg instanceof PayOrderDO payOrderDO) {
            return executePayOrderTransaction(payOrderDO);
        }
        if (arg instanceof OrderCreateTransactionContext context) {
            return executeOrderCreateTransaction(context);
        }
        log.warn("事务消息本地参数异常, arg={}", arg);
        return RocketMQLocalTransactionState.ROLLBACK;
    }

    private RocketMQLocalTransactionState executePayOrderTransaction(PayOrderDO payOrderDO) {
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

    private RocketMQLocalTransactionState executeOrderCreateTransaction(OrderCreateTransactionContext context) {
        StockTaskMessage stockTaskMessage = context.getStockTaskMessage();
        try {
            Boolean saved = transactionTemplate.execute(status -> {
                saveStockDeductLog(context);
                saveOrder(context);
                return true;
            });
            if (!Boolean.TRUE.equals(saved)) {
                return RocketMQLocalTransactionState.ROLLBACK;
            }
            try {
                redisUtil.set(
                        TASK_PRODUCT_STOCK + stockTaskMessage.getSerialNo(),
                        stockTaskMessage,
                        TASK_PRODUCT_STOCK_TIME,
                        TASK_PRODUCT_STOCK_TIME_UNIT
                );
            } catch (Exception e) {
                log.warn("库存扣减任务{}补偿上下文写入Redis失败, 将依赖数据库message_body兜底",
                        stockTaskMessage.getSerialNo(), e);
            }
            return RocketMQLocalTransactionState.COMMIT;
        } catch (Exception e) {
            log.warn("库存扣减事务消息本地事务执行失败, deductNo={}", stockTaskMessage.getSerialNo(), e);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    private void saveStockDeductLog(OrderCreateTransactionContext context) {
        StockTaskMessage stockTaskMessage = context.getStockTaskMessage();
        StockDeductLogDO stockDeductLogDO = new StockDeductLogDO();
        stockDeductLogDO.setDeductNo(stockTaskMessage.getSerialNo());
        stockDeductLogDO.setStatus(0);
        stockDeductLogDO.setTryCount(0);
        stockDeductLogDO.setMessageBody(JSON.toJSONString(stockTaskMessage));
        stockDeductLogDO.setOrderNo(context.getOrder().getOrderNo());
        if (stockDeductLogMapper.insert(stockDeductLogDO) != 1) {
            throw new RuntimeException("库存扣减流水创建失败");
        }
    }

    private void saveOrder(OrderCreateTransactionContext context) {
        OrderDO order = context.getOrder();
        if (orderMapper.insert(order) != 1) {
            throw new RuntimeException("订单创建失败");
        }
        for (ProductDO product : context.getProducts()) {
            ProductStockLogDO productStockLogDO = new ProductStockLogDO();
            productStockLogDO.setSerialNo(context.getStockTaskMessage().getSerialNo());
            productStockLogDO.setProductId(product.getId());
            productStockLogDO.setCount(-context.getProductIdCountMap().get(product.getId()));
            productStockLogDO.setStatus(0);
            if (productStockLogMapper.insert(productStockLogDO) != 1) {
                throw new RuntimeException("商品库存流水创建失败");
            }

            OrderItemDO orderItemDO = new OrderItemDO();
            orderItemDO.setOrderId(order.getId());
            orderItemDO.setProductId(product.getId());
            orderItemDO.setProductName(product.getName());
            orderItemDO.setProductPrice(product.getPrice());
            orderItemDO.setProductCount(context.getProductIdCountMap().get(product.getId()));
            orderItemDO.setTotalPrice(product.getPrice().multiply(new BigDecimal(orderItemDO.getProductCount())));
            orderItemDO.setProductCover(product.getCover());
            if (orderItemMapper.insert(orderItemDO) != 1) {
                throw new RuntimeException("订单明细创建失败");
            }
        }
        if (shoppingCartMapper.deleteBatchIds(context.getShoppingCartIds()) < 1) {
            throw new RuntimeException("购物车清理失败");
        }
    }

    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {
        String messageKey = msg.getHeaders().get(RocketMQHeaders.KEYS, String.class);
        if (messageKey == null) {
            log.warn("事务消息回查缺少message key");
            return RocketMQLocalTransactionState.UNKNOWN;
        }
        try {
            Long count = payOrderMapper.selectCount(new LambdaQueryWrapper<PayOrderDO>()
                    .eq(PayOrderDO::getPayNo, messageKey));
            if (count != null && count > 0) {
                return RocketMQLocalTransactionState.COMMIT;
            }
            count = stockDeductLogMapper.selectCount(new LambdaQueryWrapper<StockDeductLogDO>()
                    .eq(StockDeductLogDO::getDeductNo, messageKey));
            return count != null && count > 0
                    ? RocketMQLocalTransactionState.COMMIT
                    : RocketMQLocalTransactionState.ROLLBACK;
        } catch (Exception e) {
            log.warn("事务消息回查失败, messageKey={}", messageKey, e);
            return RocketMQLocalTransactionState.UNKNOWN;
        }
    }
}
