package com.wcw.xinyumall.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wcw.xinyumall.entity.pojo.ProductDO;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ProductSortUtil {
    private static final Map<Integer, Consumer<LambdaQueryWrapper<ProductDO>>> sortMap = new HashMap<>();
    static {
        sortMap.put(11, wrapper -> wrapper.orderByDesc(ProductDO::getSales));
        sortMap.put(10, wrapper -> wrapper.orderByAsc(ProductDO::getSales));
        sortMap.put(21, wrapper -> wrapper.orderByDesc(ProductDO::getPrice));
        sortMap.put(20, wrapper -> wrapper.orderByAsc(ProductDO::getPrice));
        sortMap.put(31, wrapper -> wrapper.orderByDesc(ProductDO::getCreateTime));
        sortMap.put(30, wrapper -> wrapper.orderByAsc(ProductDO::getCreateTime));
    }
    public static boolean getSortWrapper(Integer sortNum,LambdaQueryWrapper<ProductDO> wrapper) {
        Consumer<LambdaQueryWrapper<ProductDO>> func=sortMap.get(sortNum);
        if (func != null) {
            func.accept(wrapper);
            return true;
        }
        return false;
    }
}
