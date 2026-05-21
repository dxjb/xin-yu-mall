package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.RedisUtil;
import com.wcw.xinyumall.dto.RedisData;
import com.wcw.xinyumall.entity.CategoryDO;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.vo.admin.request.CategoryAddReqVO;
import com.wcw.xinyumall.vo.admin.request.CategoryStatusReqVO;
import com.wcw.xinyumall.vo.admin.request.CategoryUpdateReqVO;
import com.wcw.xinyumall.vo.admin.response.CategoryPageRespVO;
import com.wcw.xinyumall.vo.admin.response.CategoryRespVO;
import com.wcw.xinyumall.vo.admin.response.CategoryTreeRespVO;
import com.wcw.xinyumall.vo.app.response.ChildrenCategoryRespVO;
import com.wcw.xinyumall.mapper.CategoryMapper;
import com.wcw.xinyumall.service.CategoryService;
import com.wcw.xinyumall.service.ProductService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static com.wcw.xinyumall.common.constants.CaffeineConstants.*;
import static com.wcw.xinyumall.common.constants.RedisConstsants.*;
import static com.wcw.xinyumall.common.constants.RocketMQConstants.*;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, CategoryDO> implements CategoryService {

    @Lazy
    @Resource
    private ProductService productServiceImpl;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private CacheManager cacheManager;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 获取子分类
     * @return 子分类
     */
    @Override
    public List<ChildrenCategoryRespVO> getChildrenCategory(Long parentId) {
        //本地缓存
        Cache categoryCache = cacheManager.getCache(CATEGORY_CACHE);
        if (categoryCache!=null){
            List<ChildrenCategoryRespVO> list = categoryCache.get(CHILDREN_CATEGORY_CACHE_KEY + parentId, List.class);
            if (list!=null){
                return list;
            }
        }
        //redis缓存
        RedisData<List<ChildrenCategoryRespVO>> redisData = redisUtil.get(REDIS_CHILDREN_CATEGORY_CACHE+ parentId, RedisData.class);
        if (redisData == null){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CHILDREN_CATEGORY_CACHE_LOCK+ parentId,parentId, CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE, CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateChildrenCategoryCache(parentId);
            }
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        List<ChildrenCategoryRespVO> list = redisData.getData();
        if (redisData.getExpireTime().isBefore(LocalDateTime.now())){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CHILDREN_CATEGORY_CACHE_LOCK+ parentId,parentId, CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE, CHILDREN_CATEGORY_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateChildrenCategoryCache(parentId);
            }
            if (list == null){
                throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_MAX);
            }
            return list;
        }
        if (list == null){
            //防止缓存穿透
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_MAX);
        }
        //redis存在有效缓存
        if (categoryCache!=null) {
            categoryCache.put(CHILDREN_CATEGORY_CACHE_KEY+ parentId, list);
        }
        return list;
    }

    /**
     * 获取分类列表
     * @param pageNo 页码
     * @param pageSize 页大小
     * @param level 分类等级
     * @param keyword 关键字
     * @param status 状态
     * @return 分类列表
     */
    @Override
    public PageResult<CategoryPageRespVO> pageCategory(Integer pageNo, Integer pageSize, Integer level, String keyword, Integer status) {
        Page<CategoryDO> categoryDOPage = new Page<>(pageNo, pageSize);
        Page<CategoryDO> page = this.lambdaQuery()
                .eq(CategoryDO::getDeleted, 0)
                .ne(CategoryDO::getId,0)
                .like(StrUtil.isNotBlank( keyword),CategoryDO::getName, keyword)
                .eq(level!=null,CategoryDO::getLevel, level)
                .eq(status!=null,CategoryDO::getStatus, status)
                .orderByAsc(CategoryDO::getSort)
                .page(categoryDOPage);
        List<CategoryDO> records = page.getRecords();
        List<CategoryPageRespVO> categoryPageRespVOS = BeanUtil.copyToList(records, CategoryPageRespVO.class);
        Long total = page.getTotal();
        return new PageResult<>(total,categoryPageRespVOS);
    }

    /**
     * 获取分类树
     * @return 分类树
     */
    @Override
    public List<CategoryTreeRespVO> getCategoryTree() {
        //本地缓存
        Cache categoryCache = cacheManager.getCache(CATEGORY_CACHE);
        if (categoryCache!=null){
            List<CategoryTreeRespVO> list = categoryCache.get(CATEGORY_TREE_CACHE_KEY, List.class);
            if (list!=null){
                return list;
            }
        }
        //redis缓存
        RedisData<List<CategoryTreeRespVO>> redisData = redisUtil.get(REDIS_CATEGORY_TREE_CACHE, RedisData.class);
        if (redisData == null){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CATEGORY_TREE_CACHE_LOCK,1, CATEGORY_TREE_CACHE_LOCK_EXPIRE, CATEGORY_TREE_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateCategoryTreeCache();
            }
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        List<CategoryTreeRespVO> list = redisData.getData();
        if (redisData.getExpireTime().isBefore(LocalDateTime.now())){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CATEGORY_TREE_CACHE_LOCK,1, CATEGORY_TREE_CACHE_LOCK_EXPIRE, CATEGORY_TREE_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateCategoryTreeCache();
            }
            if (list == null){
                throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
            }
            return list;
        }
        if (list == null){
            //防止缓存穿透
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        //redis存在有效缓存
        if (categoryCache!=null) {
            categoryCache.put(CATEGORY_TREE_CACHE_KEY,list);
        }
        return list;
    }

    /**
     * 获取分类
     * @param id 分类id
     * @return 分类
     */
    @Override
    public CategoryRespVO getCategory(Long id) {
        //本地缓存
        Cache categoryCache = cacheManager.getCache(CATEGORY_CACHE);
        if (categoryCache!=null){
            CategoryRespVO categoryRespVO = categoryCache.get(CATEGORY_CACHE_KEY+id, CategoryRespVO.class);
            if (categoryRespVO!=null){
                return categoryRespVO;
            }
        }
        //redis缓存
        RedisData<CategoryRespVO> redisData = redisUtil.get(REDIS_CATEGORY_CACHE+id, RedisData.class);
        if (redisData == null){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CATEGORY_CACHE_LOCK+id,id, CATEGORY_CACHE_LOCK_EXPIRE, CATEGORY_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateCategoryCache(id);
            }
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        CategoryRespVO categoryRespVO = redisData.getData();
        if (redisData.getExpireTime().isBefore(LocalDateTime.now())){
            //异步更新缓存
            Boolean lock = redisUtil.setnx(CATEGORY_CACHE_LOCK+id,id, CATEGORY_CACHE_LOCK_EXPIRE, CATEGORY_CACHE_LOCK_EXPIRE_UNIT);
            if (lock){
                updateCategoryCache(id);
            }
            if (categoryRespVO == null){
                throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
            }
            return categoryRespVO;
        }
        if (categoryRespVO == null){
            //防止缓存穿透
            throw new BusinessException(ResultCodeEnum.SERVER_BUSY);
        }
        //redis存在有效缓存
        if (categoryCache!=null) {
            categoryCache.put(CATEGORY_CACHE_KEY+id,categoryRespVO);
        }
        return categoryRespVO;
    }

    /**
     * 添加分类
     * @param categoryAddReqVO 分类信息
     */
    @Override
    public void addCategory(CategoryAddReqVO categoryAddReqVO) {
        String name = categoryAddReqVO.getName();
        CategoryDO category = this.lambdaQuery()
                .eq(CategoryDO::getName, name)
                .eq(CategoryDO::getDeleted, 0)
                .one();
        if (category != null){
            throw new BusinessException(ResultCodeEnum.CATEGORY_EXIST);
        }
        Long parentId = categoryAddReqVO.getParentId();
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .one();
        if(categoryParentDO==null||categoryParentDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_NOT_EXIST);
        }
        if(categoryParentDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_DISABLE);
        }
        if(categoryParentDO.getLevel()>=3){
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_MAX);
        }
        CategoryDO categoryDO = BeanUtil.copyProperties(categoryAddReqVO, CategoryDO.class);
        categoryDO.setLevel(categoryParentDO.getLevel()+1);
        categoryDO.setPath(categoryParentDO.getPath()+"/"+categoryParentDO.getId());
        boolean save = this.save(categoryDO);
        if (!save){
            throw new BusinessException(ResultCodeEnum.CATEGORY_ADD_FAIL);
        }
        redisUtil.delete(REDIS_CATEGORY_TREE_CACHE);
        redisUtil.delete(REDIS_CHILDREN_CATEGORY_CACHE+categoryDO.getParentId());
        Cache cache = cacheManager.getCache(CATEGORY_CACHE);
        if (cache!=null){
            cache.evict(CHILDREN_CATEGORY_CACHE_KEY+categoryDO.getParentId());
            cache.evict(CATEGORY_TREE_CACHE_KEY);
        }
    }

    /**
     * 修改分类
     * @param categoryId 分类id
     * @param categoryUpdateReqVO 分类信息
     */
    @Override
    public void updateCategory(Long categoryId, CategoryUpdateReqVO categoryUpdateReqVO) {
        String name = categoryUpdateReqVO.getName();
        CategoryDO category = this.lambdaQuery()
                .eq(CategoryDO::getName, name)
                .eq(CategoryDO::getDeleted, 0)
                .ne(CategoryDO::getId, categoryId)
                .one();
        if (category != null){
            throw new BusinessException(ResultCodeEnum.CATEGORY_EXIST);
        }
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null || categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        Long parentId = categoryUpdateReqVO.getParentId();
        CategoryDO categoryParentDO = this.lambdaQuery()
                .eq(CategoryDO::getId, parentId)
                .one();
        if(categoryParentDO==null || categoryParentDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_NOT_EXIST);
        }
        if(categoryParentDO.getStatus()==0){
            throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_DISABLE);
        }
        if (Objects.equals(parentId, categoryId)) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }

        if (categoryParentDO.getPath().contains("/" + categoryId + "/")) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_ERROR);
        }

        if (categoryParentDO.getLevel() >= 3) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_LEVEL_MAX);
        }
        CategoryDO categoryUpdateDO = BeanUtil.copyProperties(categoryUpdateReqVO, CategoryDO.class);
        categoryUpdateDO.setLevel(categoryParentDO.getLevel()+1);
        categoryUpdateDO.setPath(categoryParentDO.getPath()+"/"+categoryParentDO.getId());
        categoryUpdateDO.setId(categoryId);
        boolean update = this.updateById(categoryUpdateDO);
        if (!update){
            throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
        }
        redisUtil.delete(REDIS_CATEGORY_TREE_CACHE);
        redisUtil.delete(REDIS_CHILDREN_CATEGORY_CACHE+categoryDO.getParentId());
        redisUtil.delete(REDIS_CATEGORY_CACHE+categoryId);
        Cache cache = cacheManager.getCache(CATEGORY_CACHE);
        if (cache!=null){
            cache.evict(CHILDREN_CATEGORY_CACHE_KEY+categoryDO.getParentId());
            cache.evict(CATEGORY_TREE_CACHE_KEY);
            cache.evict(CATEGORY_CACHE_KEY+categoryId);
        }
    }

    /**
     * 修改分类状态
     * @param categoryId 分类id
     * @param categoryStatusReqVO 分类状态信息
     */
    @Override
    public void updateCategoryStatus(Long categoryId, CategoryStatusReqVO categoryStatusReqVO) {
        Integer status = categoryStatusReqVO.getStatus();
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null||categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        if (status==1){
            if(categoryDO.getStatus()==1){
                throw new BusinessException(ResultCodeEnum.CATEGORY_ENABLE);
            }
            CategoryDO fatherDO = this.lambdaQuery()
                    .eq(CategoryDO::getId, categoryDO.getParentId())
                    .eq(CategoryDO::getDeleted, 0)
                    .eq(CategoryDO::getStatus, 1)
                    .one();
            if (fatherDO==null){
                throw new BusinessException(ResultCodeEnum.CATEGORY_FATHER_DISABLE);
            }
            boolean update = this.lambdaUpdate()
                    .eq(CategoryDO::getId, categoryId)
                    .set(CategoryDO::getStatus, 1)
                    .update();
            if (!update){
                throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
            }
            redisUtil.delete(REDIS_CATEGORY_TREE_CACHE);
            redisUtil.delete(REDIS_CHILDREN_CATEGORY_CACHE+categoryDO.getParentId());
            redisUtil.delete(REDIS_CATEGORY_CACHE+categoryId);
            Cache cache = cacheManager.getCache(CATEGORY_CACHE);
            if (cache!=null){
                cache.evict(CHILDREN_CATEGORY_CACHE_KEY+categoryDO.getParentId());
                cache.evict(CATEGORY_TREE_CACHE_KEY);
                cache.evict(CATEGORY_CACHE_KEY+categoryId);
            }
        }
        else{
            if(categoryDO.getStatus()==0){
                throw new BusinessException(ResultCodeEnum.CATEGORY_DISABLE);
            }
            String path = categoryDO.getPath();
            List<CategoryDO> list = this.lambdaQuery()
                    .likeRight(CategoryDO::getPath,path+"/"+categoryDO.getId())
                    .eq(CategoryDO::getDeleted, 0)
                    .eq(CategoryDO::getStatus, 1)
                    .list();
            if (!list.isEmpty()){
                throw new BusinessException(ResultCodeEnum.CATEGORY_CHILD_ENABLE);
            }
            List<ProductDO> products= productServiceImpl.lambdaQuery()
                    .eq(ProductDO::getCategoryId, categoryId)
                    .eq(ProductDO::getDeleted, 0)
                    .eq(ProductDO::getStatus, 1)
                    .list();
            if (!products.isEmpty()){
                throw new BusinessException(ResultCodeEnum.CATEGORY_PRODUCT_ON_SALE);
            }
            boolean update = this.lambdaUpdate()
                    .eq(CategoryDO::getId, categoryId)
                    .set(CategoryDO::getStatus, 0)
                    .update();
            if (!update){
                throw new BusinessException(ResultCodeEnum.CATEGORY_UPDATE_FAIL);
            }
            redisUtil.delete(REDIS_CATEGORY_TREE_CACHE);
            redisUtil.delete(REDIS_CHILDREN_CATEGORY_CACHE+categoryDO.getParentId());
            redisUtil.delete(REDIS_CATEGORY_CACHE+categoryId);
            Cache cache = cacheManager.getCache(CATEGORY_CACHE);
            if (cache!=null){
                cache.evict(CHILDREN_CATEGORY_CACHE_KEY+categoryDO.getParentId());
                cache.evict(CATEGORY_TREE_CACHE_KEY);
                cache.evict(CATEGORY_CACHE_KEY+categoryId);
            }
        }
    }

    /**
     * 删除分类
     * @param categoryId 分类id
     */
    @Override
    public void deleteCategory(Long categoryId) {
        CategoryDO categoryDO = this.lambdaQuery()
                .eq(CategoryDO::getId, categoryId)
                .one();
        if(categoryDO==null||categoryDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_EXIST);
        }
        String path = categoryDO.getPath();
        List<CategoryDO> list = this.lambdaQuery()
                .likeRight(CategoryDO::getPath, path+"/"+categoryDO.getId())
                .eq(CategoryDO::getDeleted, 0)
                .list();
        if (!list.isEmpty()){
            throw new BusinessException(ResultCodeEnum.CATEGORY_CHILD_EXIST);
        }
        List<ProductDO> products = productServiceImpl.lambdaQuery()
                .eq(ProductDO::getCategoryId, categoryId)
                .eq(ProductDO::getDeleted, 0)
                .list();
        if (!products.isEmpty()){
            throw new BusinessException(ResultCodeEnum.CATEGORY_HAVE_PRODUCT);
        }
        boolean update = this.lambdaUpdate()
                .eq(CategoryDO::getId, categoryId)
                .set(CategoryDO::getDeleted, 1)
                .update();
        if (!update){
            throw new BusinessException(ResultCodeEnum.CATEGORY_DELETE_FAIL);
        }
        redisUtil.delete(REDIS_CATEGORY_TREE_CACHE);
        redisUtil.delete(REDIS_CHILDREN_CATEGORY_CACHE+categoryDO.getParentId());
        redisUtil.delete(REDIS_CATEGORY_CACHE+categoryId);
        Cache cache = cacheManager.getCache(CATEGORY_CACHE);
        if (cache!=null){
            cache.evict(CHILDREN_CATEGORY_CACHE_KEY+categoryDO.getParentId());
            cache.evict(CATEGORY_TREE_CACHE_KEY);
            cache.evict(CATEGORY_CACHE_KEY+categoryId);
        }
    }

    private void updateChildrenCategoryCache(Long parentId){
        rocketMQTemplate.syncSend(
                CATEGORY_TOPIC + ':' + CHILDREN_CATEGORY_CACHE_UPDATE_TAG,
                MessageBuilder
                        .withPayload(parentId)
                        .setHeader(RocketMQHeaders.KEYS, parentId)
                        .build(),
                5000
        );
    }

    private void updateCategoryTreeCache(){
        rocketMQTemplate.syncSend(
                CATEGORY_TOPIC + ':' + CATEGORY_TREE_CACHE_UPDATE_TAG,
                MessageBuilder
                        .withPayload("categoryTree")
                        .setHeader(RocketMQHeaders.KEYS, "categoryTree")
                        .build(),
                5000
        );
    }

    private void updateCategoryCache(Long categoryId){
        rocketMQTemplate.syncSend(
                CATEGORY_TOPIC + ':' + CATEGORY_CACHE_UPDATE_TAG,
                MessageBuilder
                        .withPayload(categoryId)
                        .setHeader(RocketMQHeaders.KEYS, categoryId)
                        .build(),
                5000
        );
    }
}
