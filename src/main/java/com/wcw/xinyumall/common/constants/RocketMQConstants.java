package com.wcw.xinyumall.common.constants;

public class RocketMQConstants {
    //库存主题
    public static final String INVENTORY_TOPIC = "inventory-topic";
    //数据库库存扣减Tag
    public static final String STOCK_DEDUCT_TAG = "stock-deduct-tag";
    //数据库库存扣减消费者组
    public static final String STOCK_DEDUCT_GROUP = "stock-deduct-group";
    //数据库库存释放Tag
    public static final String STOCK_RELEASE_TAG = "stock-release-tag";
    //数据库库存释放消费者组
    public static final String STOCK_RELEASE_GROUP = "stock-release-group";

    //订单主题
    public static final String ORDER_TOPIC = "order-topic";
    //订单超时取消Tag
    public static final String ORDER_TIMEOUT_CANCEL_TAG = "order-timeout-cancel-tag";
    //订单超时取消消费者组
    public static final String ORDER_TIMEOUT_CANCEL_GROUP = "order-timeout-cancel-group";
    //模拟支付Tag
    public static final String MOCK_PAY_TAG = "mock-pay-tag";
    //模拟支付消费者组
    public static final String MOCK_PAY_GROUP = "mock-pay-group";

    //商品主题
    public static final String PRODUCT_TOPIC = "product-topic";
    //商品缓存更新Tag
    public static final String PRODUCT_CACHE_UPDATE_TAG = "product-cache-update-tag";
    //商品缓存更新消费者组
    public static final String PRODUCT_CACHE_UPDATE_GROUP = "product-cache-update-group";

    //分类主题
    public static final String CATEGORY_TOPIC = "category-topic";
    //子分类缓存更新Tag
    public static final String CHILDREN_CATEGORY_CACHE_UPDATE_TAG = "children-category-cache-update-tag";
    //子分类缓存更新消费者组
    public static final String CHILDREN_CATEGORY_CACHE_UPDATE_GROUP = "children-category-cache-update-group";
    //分类缓存更新Tag
    public static final String CATEGORY_CACHE_UPDATE_TAG = "category-cache-update-tag";
    //分类缓存更新消费者组
    public static final String CATEGORY_CACHE_UPDATE_GROUP = "category-cache-update-group";
    //分类树缓存更新Tag
    public static final String CATEGORY_TREE_CACHE_UPDATE_TAG = "category-tree-cache-update-tag";
    //分类树缓存更新消费者组
    public static final String CATEGORY_TREE_CACHE_UPDATE_GROUP = "category-tree-cache-update-group";
}
