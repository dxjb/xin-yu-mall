package com.wcw.xinyumall.common.constants;

import java.util.concurrent.TimeUnit;

public class RedisConstsants {
    // 用户登录验证码
    public static final String USER_LOGIN_CODE = "user:login:code:";
    public static final String USER_PASSWORD_CODE = "user:password:code:";
    //验证码持续时间
    public static final long USER_CODE_TIME = 5;
    //验证码时间单位
    public static final TimeUnit USER_CODE_TIME_UNIT = TimeUnit.MINUTES;


    //下单分布式锁
    public static final String ORDER_CREATE_LOCK = "lock:order:create:";
    //取消订单分布式锁
    public static final String ORDER_CANCEL_LOCK = "lock:order:cancel:";
    //订单支付分布式锁
    public static final String ORDER_PAY_LOCK = "lock:order:pay:";
    //订单支付回调分布式锁
    public static final String ORDER_CALLBACK_LOCK = "lock:order:callback:";
    //数据库库存修改任务锁
    public static final String STOCK_UPDATE_TASK_LOCK = "lock:stock:update:";
    //商品库存缓存重建锁
    public static final String STOCK_REBUILD_LOCK = "lock:stock:rebuild:";
    //定时任务分布式锁
    public static final String SCHEDULE_TASK_LOCK = "lock:scheduleTask:";
    //商品缓存分布式锁
    public static final String PRODUCT_CACHE_LOCK = "lock:product:cache:";
    //商品缓存锁过期时间
    public static final int PRODUCT_CACHE_LOCK_EXPIRE = 2;
    //商品缓存锁过期时间单位
    public static final TimeUnit PRODUCT_CACHE_LOCK_EXPIRE_UNIT = TimeUnit.MINUTES;
    //子分类缓存分布式锁
    public static final String CHILDREN_CATEGORY_CACHE_LOCK = "lock:childrenCategory:cache:";
    //子分类缓存锁过期时间
    public static final int CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE = 3;
    //子分类缓存锁过期时间单位
    public static final TimeUnit CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE_UNIT = TimeUnit.MINUTES;
    //分类树缓存分布式锁
    public static final String CATEGORY_TREE_CACHE_LOCK = "lock:categoryTree:cache";
    //分类树缓存锁过期时间
    public static final int CATEGORY_TREE_CACHE_LOCK_EXPIRE = 5;
    //分类树缓存锁过期时间单位
    public static final TimeUnit CATEGORY_TREE_CACHE_LOCK_EXPIRE_UNIT = TimeUnit.MINUTES;
    //分类缓存分布式锁
    public static final String CATEGORY_CACHE_LOCK = "lock:category:cache:";
    //分类缓存锁过期时间
    public static final int CATEGORY_CACHE_LOCK_EXPIRE = 5;
    //分类缓存锁过期时间单位
    public static final TimeUnit CATEGORY_CACHE_LOCK_EXPIRE_UNIT = TimeUnit.MINUTES;
    //购物车分布式锁
    public static final String SHOPPING_CART_LOCK = "lock:shoppingCart:";

    //商品库存
    public static final String PRODUCT_STOCK = "product:stock:";
    //商品库存任务
    public static final String TASK_PRODUCT_STOCK = "task:productStock:";
    //商品库存任务保存时间
    public static final long TASK_PRODUCT_STOCK_TIME = 3;
    //商品库存任务时间单位
    public static final TimeUnit TASK_PRODUCT_STOCK_TIME_UNIT = TimeUnit.DAYS ;


    //商品缓存key
    public static final String REDIS_PRODUCT_CACHE = "cache:product:";
    //商品缓存时间
    public static final int REDIS_PRODUCT_CACHE_TIME = 5;
    //子分类缓存key
    public static final String REDIS_CHILDREN_CATEGORY_CACHE = "cache:childrenCategory:";
    //子分类缓存时间
    public static final int REDIS_CHILDREN_CATEGORY_CACHE_TIME = 30;
    //分类树缓存key
    public static final String REDIS_CATEGORY_TREE_CACHE = "cache:categoryTree";
    //分类树缓存时间
    public static final int REDIS_CATEGORY_TREE_CACHE_TIME = 30;
    //分类缓存key
    public static final String REDIS_CATEGORY_CACHE = "cache:category:";
    //分类缓存时间
    public static final int REDIS_CATEGORY_CACHE_TIME = 30;

    //商品库存缓存重建任务游标
    public static final String REDIS_STOCK_REBUILD_CURSOR = "task:rebuildcursor";

    //商品布隆过滤
    public static final String PRODUCT_BLOOM = "bloom:product";
}
