package com.wcw.xinyumall.dto;

import com.wcw.xinyumall.common.message.StockTaskMessage;
import com.wcw.xinyumall.entity.OrderDO;
import com.wcw.xinyumall.entity.ProductDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateTransactionContext {
    private OrderDO order;
    private List<ProductDO> products;
    private List<Long> shoppingCartIds;
    private HashMap<Long, Integer> productIdCountMap;
    private StockTaskMessage stockTaskMessage;
}
