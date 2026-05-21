package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.*;
import com.wcw.xinyumall.mapper.*;
import com.wcw.xinyumall.vo.app.request.OrderConfirmReqVO;
import com.wcw.xinyumall.vo.app.request.OrderCreateReqVO;
import com.wcw.xinyumall.service.*;
import com.wcw.xinyumall.vo.app.response.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderDO> implements OrderService {

    @Resource
    @Lazy
    private OrderServiceImpl orderServiceImpl;
    @Resource
    private ShoppingCartService shoppingCartServiceImpl;
    @Resource
    private ReceiverService receiverServiceImpl;
    @Resource
    private OrderItemService orderItemServiceImpl;
    @Resource
    private ProductService productServiceImpl;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private RocketMQTemplate rocketMQTemplate;
    @Resource
    private StockDeductLogMapper stockDeductLogMapper;
    @Resource
    private StockReleaseLogMapper stockReleaseLogMapper;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private ProductStockLogMapper productStockLogMapper;
    @Resource
    private ProductMapper productMapper;

    /**
     * 创建订单
     * @param orderCreateReqVO 创建订单参数
     * @return 订单编号
     */
    //TODO:优惠卷
    @Override
    public String createOrder(OrderCreateReqVO orderCreateReqVO) {
        Long userId = ContextUtil.getUserId();
        //防单个用户短时间重复下单
        RLock lock = redissonClient.getLock(ORDER_CREATE_LOCK + orderCreateReqVO.getOrderNo());
        boolean result = false;
        try {
            result = lock.tryLock();
            if (!result){
                throw new BusinessException(ResultCodeEnum.ORDER_CREATE_REPEAT);
            }
            OrderDO order = this.lambdaQuery()
                    .eq(OrderDO::getOrderNo, orderCreateReqVO.getOrderNo())
                    .one();
            if (order != null){
                throw new BusinessException(ResultCodeEnum.ORDER_CREATE_REPEAT);
            }
            //只有一个请求创建订单
            List<String> keys = new ArrayList<>();//lua脚本keys
            List<String> args = new ArrayList<>();//lua脚本args
            // 生成订单DO
            OrderDO orderDO = new OrderDO();
            String orderNo = orderCreateReqVO.getOrderNo();
            orderDO.setOrderNo(orderNo);
            orderDO.setUserId(userId);
            //计算总价
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<Long> shoppingCartIds = orderCreateReqVO.getShoppingCartIds();
            if (shoppingCartIds == null || shoppingCartIds.isEmpty()){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
            }
            List<ShoppingCartDO> list = shoppingCartServiceImpl.lambdaQuery()
                    .eq(ShoppingCartDO::getUserId,userId)
                    .in(ShoppingCartDO::getId, shoppingCartIds)
                    .list();
            if (list == null || list.isEmpty() || list.size() != shoppingCartIds.size()){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
            }
            HashMap<Long, Integer> productIdCountMap = new HashMap<>();
            ArrayList<Long> productIds = new ArrayList<>();
            for(ShoppingCartDO shoppingCartDO : list){
                if (shoppingCartDO.getCount()<=0){
                    throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
                }
                productIdCountMap.put(shoppingCartDO.getProductId(),shoppingCartDO.getCount());
                productIds.add(shoppingCartDO.getProductId());
            }
            List<ProductDO> products = productServiceImpl.lambdaQuery()
                    .in(ProductDO::getId, productIds)
                    .eq(ProductDO::getDeleted, 0)
                    .eq(ProductDO::getStatus, 1)
                    .list();
            if (products == null || products.isEmpty()){
                throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
            }
            if (products.size()!=orderCreateReqVO.getSize()){
                throw new BusinessException(ResultCodeEnum.PRODUCT_INFORMATION_ERROR);
            }
            for(ProductDO productDO : products){
                BigDecimal price =productDO.getPrice().multiply(new BigDecimal(productIdCountMap.get(productDO.getId())));
                totalAmount = totalAmount.add(price);
                keys.add(PRODUCT_STOCK + productDO.getId());
                args.add(String.valueOf(productIdCountMap.get(productDO.getId())));
                if (!redisUtil.hasKey(PRODUCT_STOCK + productDO.getId())){
                    //库存缓存恢复
                    Long productId = productDO.getId();
                    RLock rebuildLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + productId).readLock();
                    rebuildLock.lock();
                    try{
                        if (redisUtil.hasKey(PRODUCT_STOCK+productId)){
                            throw new RuntimeException("缓存已恢复");
                        }
                        orderServiceImpl.stockRebuild(productId);
                    }catch (Exception e){
                        if (!redisUtil.hasKey(PRODUCT_STOCK+productId)){
                            log.warn("库存缓存恢复失败");
                        }
                    }finally {
                        rebuildLock.unlock();
                    }
                }
            }
            orderDO.setTotalAmount(totalAmount);
            //TODO:优惠卷
            orderDO.setPayAmount(totalAmount);
            //收件人信息
            ReceiverDO receiverDO = receiverServiceImpl.lambdaQuery()
                    .eq(ReceiverDO::getId,orderCreateReqVO.getReceiverId())
                    .one();
            if (receiverDO == null || receiverDO.getDeleted()==1){
                throw new BusinessException(ResultCodeEnum.RECEIVER_NOT_EXIST);
            }
            if (!receiverDO.getUserId().equals(userId)){
                throw new BusinessException(ResultCodeEnum.FORBIDDEN);
            }
            orderDO.setReceiverName(receiverDO.getName());
            orderDO.setReceiverPhone(receiverDO.getPhone());
            orderDO.setReceiverAddress(receiverDO.getAddress());
            orderDO.setRemark(orderCreateReqVO.getRemark());
            orderDO.setExpireTime(LocalDateTime.now().plusMinutes(10));
            // 检查库存防超卖
            DefaultRedisScript<Long> script = new DefaultRedisScript<>();
            script.setScriptText(
                    """
                            -- 1. 遍历检查库存
                            for i = 1, #KEYS do
                                local stock = redis.call('get', KEYS[i])
                                local count = tonumber(ARGV[i])
                           
                                -- 库存 key 不存在，说明缓存丢失，需要重建
                                if stock == false then
                                    return -i
                                end
                            
                                stock = tonumber(stock)
                            
                                if stock < count then
                                    return 0
                                end
                            end
                            
                            -- 2. 扣库存
                            for i = 1, #KEYS do
                                redis.call('decrby', KEYS[i], ARGV[i])
                            end
                            
                            return 1
                            """
            );
            script.setResultType(Long.class);
            //核心优化:读写锁防止redis扣减与数据库扣减不一致,导致重建数据异常
            for(Long productId: productIds) {
                RLock rLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + productId).readLock();
                rLock.lock();
            }
            try {
                Long luaResult = (Long)redisUtil.lua(script,keys,args);
                if(luaResult == 0L){
                    throw new BusinessException(ResultCodeEnum.PRODUCT_STOCK_NOT_ENOUGH);
                }
                if (luaResult < 0L){
                    throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
                }
                try {
                    orderServiceImpl.createOrderTransaction(orderDO,products,shoppingCartIds,productIdCountMap,productIds,args);
                    try{expireCancel(orderNo);
                    }catch (Exception e){
                        log.warn("订单取消任务{}发送失败!",orderNo,e);
                    }
                } catch (Exception e) {
                    redisStockCompensate(keys,args);
                    throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
                }
            } catch (BusinessException e) {
                throw  e;
            } finally {
                for (Long productId:productIds){
                    RLock rLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + productId).readLock();
                    rLock.unlock();
                }
            }
            return orderNo;
        } catch (Exception e) {
            log.warn("订单创建失败!",e);
            throw e;
        } finally {
            if (result){
                lock.unlock();
            }
        }
    }

    /**
     * 订单确认
     * @param reqVO 订单确认参数
     */
    @Override
    public OrderConfirmRespVO confirm(OrderConfirmReqVO reqVO) {
        List<Long> shoppingCartIds = reqVO.getShoppingCartIds();
        Long userId = ContextUtil.getUserId();
        if (shoppingCartIds == null || shoppingCartIds.isEmpty()){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
        }
        List<ShoppingCartDO> list = shoppingCartServiceImpl.lambdaQuery()
                .in(ShoppingCartDO::getId, shoppingCartIds)
                .eq(ShoppingCartDO::getUserId,userId)
                .list();
        if (list == null || list.isEmpty() || list.size() != shoppingCartIds.size()){
            throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
        }
        HashMap<Long, Integer> productIdCountMap = new HashMap<>();
        ArrayList<Long> productIds = new ArrayList<>();
        for(ShoppingCartDO shoppingCartDO : list){
            if (shoppingCartDO.getCount()<=0){
                throw new BusinessException(ResultCodeEnum.SHOPPING_CART_ERROR);
            }
            productIdCountMap.put(shoppingCartDO.getProductId(),shoppingCartDO.getCount());
            productIds.add(shoppingCartDO.getProductId());
        }
        List<ProductDO> products = productServiceImpl.lambdaQuery()
                .in(ProductDO::getId, productIds)
                .eq(ProductDO::getDeleted, 0)
                .eq(ProductDO::getStatus, 1)
                .list();
        if (products == null || products.isEmpty()){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        List<ProductConfirmVO> productConfirmVOS = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for(ProductDO productDO : products){
            ProductConfirmVO productConfirmVO = new ProductConfirmVO();
            productConfirmVO.setProductId(productDO.getId());
            productConfirmVO.setProductName(productDO.getName());
            productConfirmVO.setProductCover(productDO.getCover());
            productConfirmVO.setProductCount(productIdCountMap.get(productDO.getId()));
            productConfirmVO.setProductPrice(productDO.getPrice());
            productConfirmVO.setTotalPrice(productDO.getPrice().multiply(new BigDecimal(productIdCountMap.get(productDO.getId()))));
            totalAmount = totalAmount.add(productConfirmVO.getTotalPrice());
            productConfirmVOS.add(productConfirmVO);
        }
        ReceiverDO receiverDO = receiverServiceImpl.lambdaQuery()
                .eq(ReceiverDO::getUserId, userId)
                .eq(ReceiverDO::getSelected, 1)
                .one();
        ReceiverConfirmVO receiverConfirmVO = BeanUtil.copyProperties(receiverDO, ReceiverConfirmVO.class);
        OrderConfirmRespVO orderConfirmRespVO = new OrderConfirmRespVO();
        orderConfirmRespVO.setTotalAmount(totalAmount);
        orderConfirmRespVO.setReceiver(receiverConfirmVO);
        orderConfirmRespVO.setOrderItems(productConfirmVOS);
        String orderNo = IdUtil.getSnowflakeNextIdStr();
        orderConfirmRespVO.setOrderNo(orderNo);
        return orderConfirmRespVO;//前端校验选中购物车长度如果大于返回商品长度则提示用户有部分商品已下架
    }

    /**
     * 订单列表
     * @param pageNo 当前页
     * @param pageSize 每页数量
     * @param status 订单状态
     * @return 订单列表
     */
    @Override
    public PageResult<OrderPageRespVO> pageOrder(Integer pageNo, Integer pageSize, Integer status) {
        new Page<OrderDO>(pageNo,pageSize);
        Page<OrderDO> page = this.lambdaQuery()
                .eq(OrderDO::getUserId, ContextUtil.getUserId())
                .eq(OrderDO::getDeleted, 0)
                .eq(status != null, OrderDO::getOrderStatus, status)
                .orderByDesc(OrderDO::getCreateTime)
                .page(new Page<>(pageNo,pageSize));
        Long total = page.getTotal();
        List<OrderDO> orderDOS = page.getRecords();
        return new PageResult<>(total,BeanUtil.copyToList(orderDOS, OrderPageRespVO.class));
    }

    /**
     * 订单详情
     * @param orderNo 订单编号
     * @param isAdmin 是否管理员
     * @return 订单详情
     */
    @Override
    public OrderRespVO getDetail(String orderNo, Integer isAdmin) {
        OrderDO orderDO = this.lambdaQuery()
                .eq(OrderDO::getOrderNo, orderNo)
                .one();
        if (orderDO==null||orderDO.getDeleted()==1&&isAdmin==0){
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_EXIST);
        }
        if (isAdmin==0&&!orderDO.getUserId().equals(ContextUtil.getUserId())){
            throw new BusinessException(ResultCodeEnum.FORBIDDEN);
        }
        OrderRespVO orderRespVO = BeanUtil.copyProperties(orderDO, OrderRespVO.class);
        List<OrderItemDO> orderItemDOS = orderItemServiceImpl.lambdaQuery()
                .eq(OrderItemDO::getOrderId, orderDO.getId())
                .eq(isAdmin==0,OrderItemDO::getDeleted, 0)
                .list();
        orderRespVO.setOrderItems(BeanUtil.copyToList(orderItemDOS, OrderItemVO.class));
        return orderRespVO;
    }

    /**
     * 取消订单
     * @param orderNo 订单编号
     * @param isAdmin 是否管理员
     */
    @Override
    @Transactional
    public void cancel(String orderNo, Integer isAdmin) {
        //防止用户重复取消
        RLock lock = redissonClient.getLock(ORDER_CANCEL_LOCK + orderNo);
        boolean result = false;
        try {
            result = lock.tryLock();
            if (!result){
                throw new BusinessException(ResultCodeEnum.ORDER_CANCEL_REPEAT);
            }
            OrderDO orderDO = this.lambdaQuery()
                    .eq(OrderDO::getOrderNo, orderNo)
                    .one();
            if (orderDO==null||orderDO.getDeleted()==1){
                throw new BusinessException(ResultCodeEnum.ORDER_NOT_EXIST);
            }
            if (orderDO.getOrderStatus()==4){
                    throw new BusinessException(ResultCodeEnum.ORDER_CANCEL_REPEAT);
            }
            Integer oldOrderStatus = orderDO.getOrderStatus();
            if (isAdmin==0&&!orderDO.getUserId().equals(ContextUtil.getUserId())){
                throw new BusinessException(ResultCodeEnum.FORBIDDEN);
            }
            if (oldOrderStatus!=0){
                throw new BusinessException(ResultCodeEnum.ORDER_CANNOT_CANCEL);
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
                RLock rLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + orderItemDO.getProductId()).readLock();
                rLock.lock();
            }
            try {
                boolean update = this.lambdaUpdate()
                        .eq(OrderDO::getId, orderDO.getId())
                        .eq(OrderDO::getOrderStatus, 0)
                        .set(OrderDO::getOrderStatus, 4)
                        .update();
                if (!update){
                    throw new BusinessException(ResultCodeEnum.ORDER_CANCEL_FAIL);
                }
                //回退扣除的库存
                String releaseNo = IdUtil.getSnowflakeNextIdStr();
                stockRelease(productIds,args,releaseNo,orderNo);
                redisStockCompensate(keys,args);
                //退款,优惠卷 TODO
            } catch (BusinessException e) {
                throw new RuntimeException(e);
            } finally {
                for(OrderItemDO orderItemDO:orderItemDOS){
                    RLock rLock = redissonClient.getReadWriteLock(STOCK_REBUILD_LOCK + orderItemDO.getProductId()).readLock();
                    rLock.unlock();
                }
            }
        } catch (Exception e) {
            log.warn("订单取消失败",e);
            throw e;
        } finally {
            if (result){
                lock.unlock();
            }
        }
    }


    /**
     * 创建订单,扣除库存,清除购物车事务方法
     * @param orderDO 订单信息
     * @param products 商品信息
     * @param shoppingCartIds 购物车id
     * @param productIdCountMap 商品数量
     */
    @Transactional
    public void createOrderTransaction(OrderDO orderDO,List<ProductDO> products,List<Long> shoppingCartIds,HashMap<Long, Integer> productIdCountMap,List<Long> productIds,List<String> counts) {
        //任务唯一流水号
        String deductNo = IdUtil.getSnowflakeNextIdStr();

        StockTaskMessage stockTaskMessage = new StockTaskMessage(productIds,counts,deductNo);
        StockDeductLogDO stockDeductLogDO = new StockDeductLogDO();
        stockDeductLogDO.setDeductNo(deductNo);
        stockDeductLogDO.setStatus(0);
        stockDeductLogDO.setTryCount(0);
        stockDeductLogDO.setMessageBody(JSON.toJSONString(stockTaskMessage));
        //保存订单号如果库存不足人工介入取消订单
        stockDeductLogDO.setOrderNo(orderDO.getOrderNo());
        //插入扣库存流水日志
        int result = stockDeductLogMapper.insert(stockDeductLogDO);
        if (result==0){
            throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
        }
        try {
            //保存补偿上下文信息
            redisUtil.set(TASK_PRODUCT_STOCK+deductNo, stockTaskMessage,TASK_PRODUCT_STOCK_TIME,TASK_PRODUCT_STOCK_TIME_UNIT);
            //发送mq消息
            rocketMQTemplate.syncSend(
                    INVENTORY_TOPIC+':'+STOCK_DEDUCT_TAG,
                    MessageBuilder
                            .withPayload(stockTaskMessage)
                            .setHeader(RocketMQHeaders.KEYS,
                                    stockTaskMessage.getSerialNo())
                            .build(),
                    5000
            );
        } catch (Exception e) {
            log.warn("库存扣减任务{}发送失败!",stockTaskMessage.getSerialNo(),e);
        }
        //创建订单
        boolean save = this.save(orderDO);
        if (!save) {
            throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
        }
        for (ProductDO productDO : products) {
            //创建商品库存日志
            ProductStockLogDO productStockLogDO = new ProductStockLogDO();
            productStockLogDO.setSerialNo(deductNo);
            productStockLogDO.setProductId(productDO.getId());
            productStockLogDO.setCount(-productIdCountMap.get(productDO.getId()));
            productStockLogDO.setStatus(0);
            int insert = productStockLogMapper.insert(productStockLogDO);
            //创建订单项
            OrderItemDO orderItemDO = new OrderItemDO();
            orderItemDO.setOrderId(orderDO.getId());
            orderItemDO.setProductId(productDO.getId());
            orderItemDO.setProductName(productDO.getName());
            orderItemDO.setProductPrice(productDO.getPrice());
            orderItemDO.setProductCount(productIdCountMap.get(productDO.getId()));
            orderItemDO.setTotalPrice(productDO.getPrice().multiply(new BigDecimal(orderItemDO.getProductCount())));
            orderItemDO.setProductCover(productDO.getCover());
            boolean save1 = orderItemServiceImpl.save(orderItemDO);
            if (!save1||insert==0) {
                throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
            }
        }
        //删除购物车
        boolean removeByIds = shoppingCartServiceImpl.removeByIds(shoppingCartIds);
        if (!removeByIds) {
            throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
        }
    }

    /**
     * redis库存补偿
     * @param keys 库存key
     * @param args 库存数量
     */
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
        for(int i = 0; i < productIds.size(); i++){
            ProductStockLogDO productStockLogDO = new ProductStockLogDO();
            productStockLogDO.setSerialNo(releaseNo);
            productStockLogDO.setProductId(productIds.get(i));
            productStockLogDO.setCount(Integer.parseInt(counts.get(i)));
            productStockLogDO.setStatus(0);
            //插入商品库存日志
            int insert = productStockLogMapper.insert(productStockLogDO);
            if (insert==0){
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

    private void expireCancel(String orderNo){
        Message<String> message = MessageBuilder
                .withPayload(orderNo)
                .setHeader(RocketMQHeaders.KEYS,
                        orderNo)
                .build();
        rocketMQTemplate.syncSend(
                ORDER_TOPIC+':'+ORDER_TIMEOUT_CANCEL_TAG,
                message,
                5000,
                14
        );
    }

    @Transactional
    public void stockRebuild(Long productId){
        //核心优化:通过数据库行锁保证快照数据一致性,防止库存修改任务导致数据不一致
        List<ProductStockLogDO> logDOS = productStockLogMapper.listById(productId);
        Integer sum = logDOS.stream().map(ProductStockLogDO::getCount).reduce(0, Integer::sum);
        Integer stock = productMapper.getStock(productId);
        if (stock == null){
            throw new BusinessException(ResultCodeEnum.ORDER_CREATE_FAIL);
        }
        stock=stock+sum;
        redisUtil.set(PRODUCT_STOCK + productId,stock);
    }
}
