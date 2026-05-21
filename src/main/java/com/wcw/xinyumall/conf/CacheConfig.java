package com.wcw.xinyumall.conf;


import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.CATEGORY_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.PRODUCT_CACHE;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();

        // 默认配置
        manager.setCaffeine(
                Caffeine.newBuilder()
                        .maximumSize(10000)
                        .expireAfterWrite(5, TimeUnit.MINUTES)
        );

        // 商品详情
        manager.registerCustomCache(
                PRODUCT_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(10000)
                        .expireAfterWrite(5, TimeUnit.MINUTES)
                        .build()
        );

        // 分类树
        manager.registerCustomCache(
                CATEGORY_CACHE,
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .expireAfterWrite(30, TimeUnit.MINUTES)
                        .build()
        );

//        // 热卖榜
//        manager.registerCustomCache(
//                "hot",
//                Caffeine.newBuilder()
//                        .maximumSize(500)
//                        .expireAfterWrite(10, TimeUnit.MINUTES)
//                        .build()
//        );

        return manager;
    }
}
