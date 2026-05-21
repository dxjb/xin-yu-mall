package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ProductSortUtil;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.ProductPageDTO;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.CategoryDO;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.mapper.ProductMapper;
import com.wcw.xinyumall.service.CategoryService;
import com.wcw.xinyumall.service.ProductService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.PRODUCT_CACHE;
import static com.wcw.xinyumall.common.constants.CaffeineConstants.PRODUCT_CACHE_KEY;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.PRODUCT_CACHE_UPDATE_TAG;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.PRODUCT_TOPIC;

@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductDO> implements ProductService {

    @Resource
    private CategoryService categoryServiceImpl;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private CacheManager cacheManager;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 分页查询商品
     * @return PageResult<ProductPageRespVO>
     */
    @Override
    public PageResult<ProductDO> pageProduct(ProductPageDTO productPageDTO) {
        Integer pageNo = productPageDTO.getPageNo();
        Integer pageSize = productPageDTO.getPageSize();
        Long categoryId = productPageDTO.getCategoryId();
        String keyword = productPageDTO.getKeyword();
        Integer sort = productPageDTO.getSort();
        Integer desc = productPageDTO.getDesc();
        Long status = productPageDTO.getStatus();
        Integer isAdmin = productPageDTO.getIsAdmin();
        LambdaQueryWrapper<ProductDO> productDOLambdaQueryWrapper = new LambdaQueryWrapper<>();
        Page<ProductDO> productDOPage = new Page<>(pageNo, pageSize);
        if (isAdmin == 0){
            productDOLambdaQueryWrapper.eq(ProductDO::getDeleted,0);
        }
        if (status != null){
            productDOLambdaQueryWrapper.eq(ProductDO::getStatus,status);
        }
        if (categoryId != null){
            productDOLambdaQueryWrapper.eq(ProductDO::getCategoryId,categoryId);
        }
        if (StrUtil.isNotBlank(keyword)){
            productDOLambdaQueryWrapper.like(ProductDO::getName,keyword);
        }
        Integer sortNum=sort*10+desc;//排序依据
        boolean result = ProductSortUtil.getSortWrapper(sortNum, productDOLambdaQueryWrapper);
        if (!result){
            throw new BusinessException(ResultCodeEnum.PRODUCT_SORT_ERROR);
        }
        Page<ProductDO> page = this.page(productDOPage, productDOLambdaQueryWrapper);
        List<ProductDO> productDOS = page.getRecords();
        return new PageResult<>(page.getTotal(),productDOS);
    }

    /**
     * 查询商品详情
     * @param id 商品ID
     * @param isAdmin 是否是管理员
     * @return ProductRespVO
     */
    @Override
    public ProductDO getProduct(Long id,Integer isAdmin) {
        if (isAdmin == 1) {
            ProductDO productDO = this.lambdaQuery()
                    .eq(ProductDO::getId, id)
                    .one();
            if (productDO == null){
                throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
            }
            return productDO;
        }
        //本地缓存
        Cache productCache = cacheManager.getCache(PRODUCT_CACHE);
        ProductDO productDO;
        if (productCache!=null) {
            productDO = productCache.get(PRODUCT_CACHE_KEY + id, ProductDO.class);
            if (productDO!= null){
                return productDO;
            }
        }
        //redis缓存
        RedisData<ProductDO> redisData = redisUtil.get(REDIS_PRODUCT_CACHE + id, RedisData.class);
        if (redisData == null){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(PRODUCT_CACHE_LOCK + id,id, PRODUCT_CACHE_LOCK_EXPIRE, PRODUCT_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateProductCache(id);
            }
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        productDO = redisData.getData();
        if (redisData.getExpireTime().isBefore(LocalDateTime.now())){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(PRODUCT_CACHE_LOCK + id,id, PRODUCT_CACHE_LOCK_EXPIRE, PRODUCT_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateProductCache(id);
            }
            if (productDO == null){
                throw new BusinessException(ResultCodeEnum.NOT_FOUND);
            }
            return productDO;
        }
        if (productDO == null){
            //防止缓存穿透
            throw new BusinessException(ResultCodeEnum.NOT_FOUND);
        }
        //redis存在有效缓存
        if (productCache!=null) {
            productCache.put(PRODUCT_CACHE_KEY + id, productDO);
        }
        return productDO;
    }

    /**
     * 添加商品
     * @param productAddReqVO 添加商品参数
     */
    @Override
    public void addProduct(ProductAddReqVO productAddReqVO) {
        ProductDO product = new ProductDO();
        BeanUtil.copyProperties(productAddReqVO,product);
        String name = productAddReqVO.getName();
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getName, name)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (productDO != null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_EXIST);
        }
        Long categoryId = productAddReqVO.getCategoryId();
        CategoryDO categoryDO = categoryServiceImpl.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if (categoryDO == null||categoryDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if(categoryDO.getLevel() < 3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }
        boolean save = this.save(product);
        if (!save){
            throw new BusinessException(ResultCodeEnum.PRODUCT_ADD_FAIL);
        }
    }

    /**
     * 删除商品
     * @param productId 删除商品id
     */
    @Override
    public void deleteProduct(Long productId) {
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        boolean delete = this.lambdaUpdate()
                .eq(ProductDO::getId, productId)
                .set(ProductDO::getDeleted, 1)
                .update();
        if (!delete){
            throw new BusinessException(ResultCodeEnum.PRODUCT_DELETE_FAIL);
        }
        redisUtil.delete(REDIS_PRODUCT_CACHE + productId);
        Cache productCache = cacheManager.getCache(PRODUCT_CACHE);
        if (productCache!=null) {
            productCache.evict(PRODUCT_CACHE_KEY+productId);
        }
    }

    /**
     * 修改商品
     * @param productId 修改商品id
     * @param productUpdateReqVO 修改商品参数
     */
    @Override
    public void updateProduct(Long productId, ProductUpdateReqVO productUpdateReqVO) {
        String name = productUpdateReqVO.getName();
        ProductDO product = this.lambdaQuery()
                .ne(ProductDO::getId, productId)
                .eq(ProductDO::getName, name)
                .eq(ProductDO::getDeleted, 0)
                .one();
        if (product != null){
            throw new BusinessException(ResultCodeEnum.PRODUCT_EXIST);
        }
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        Long categoryId = productUpdateReqVO.getCategoryId();
        CategoryDO categoryDO = categoryServiceImpl.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if (categoryDO == null||categoryDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if(categoryDO.getLevel() < 3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }
        ProductDO productAddDO = new ProductDO();
        BeanUtil.copyProperties(productUpdateReqVO,productAddDO);
        productAddDO.setId(productId);
        boolean update = this.updateById(productAddDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.PRODUCT_UPDATE_FAIL);
        }
        redisUtil.delete(REDIS_PRODUCT_CACHE + productId);
        Cache productCache = cacheManager.getCache(PRODUCT_CACHE);
        if (productCache!=null) {
            productCache.evict(PRODUCT_CACHE_KEY+productId);
        }
    }

    /**
     * 修改商品状态
     * @param productId 商品id
     */
    @Override
    public void updateProductStatus(Long productId) {
        ProductDO productDO = this.lambdaQuery()
                .eq(ProductDO::getId, productId)
                .one();
        if (productDO == null||productDO.getDeleted() == 1){
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_EXIST);
        }
        boolean update;
        if (productDO.getStatus() == 1){
            update = this.lambdaUpdate()
                    .eq(ProductDO::getId, productId)
                    .set(ProductDO::getStatus, 0)
                    .update();
        }
        else{
            update = this.lambdaUpdate()
                    .eq(ProductDO::getId, productId)
                    .set(ProductDO::getStatus, 1)
                    .update();
        }
        if (!update){
            throw new BusinessException(ResultCodeEnum.PRODUCT_UPDATE_FAIL);
        }
        redisUtil.delete(REDIS_PRODUCT_CACHE + productId);
        Cache productCache = cacheManager.getCache(PRODUCT_CACHE);
        if (productCache!=null) {
            productCache.evict(PRODUCT_CACHE_KEY+productId);
        }
    }

    private void updateProductCache(Long productId){
        rocketMQTemplate.syncSend(
                PRODUCT_TOPIC+':'+PRODUCT_CACHE_UPDATE_TAG,
                MessageBuilder
                        .withPayload(productId)
                        .setHeader(RocketMQHeaders.KEYS, productId)
                        .build(),
                5000
        );
    }
}
