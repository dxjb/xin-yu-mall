package com.wcw.xinyumall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.entity.OrderItemDO;
import com.wcw.xinyumall.mapper.OrderItemMapper;
import com.wcw.xinyumall.service.OrderItemService;
import org.springframework.stereotype.Service;

@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItemDO> implements OrderItemService {
}
