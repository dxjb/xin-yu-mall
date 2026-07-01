package com.wcw.xinyumall.warm;

import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.mapper.ProductMapper;
import com.wcw.xinyumall.service.StockTaskService;
import jakarta.annotation.Resource;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wcw.xinyumall.common.constants.RedisConstsants.PRODUCT_BLOOM;
import static com.wcw.xinyumall.common.constants.RedisConstsants.PRODUCT_STOCK;

@Component
public class ProductWarmUpRunner implements ApplicationRunner {

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private StockTaskService stockTaskServiceImpl;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void run(ApplicationArguments args) {
        RBloomFilter<Long> bloomFilter =
                redissonClient.getBloomFilter(PRODUCT_BLOOM);
        bloomFilter.tryInit(100000L, 0.01);
        List<ProductDO> products = productMapper.getProducts();
        for (ProductDO product : products) {
            //布隆过滤器
            bloomFilter.add(product.getId());
            //库存缓存预热
            redisUtil.set(PRODUCT_STOCK + product.getId(),stockTaskServiceImpl.stockRebuild(product.getId()));
        }
    }
}