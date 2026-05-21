package com.wcw.xinyumall.common.utils;

import cn.hutool.core.bean.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    // 注入 RedisTemplate
    @Autowired
    private RedisTemplate redisTemplate;

    // 设置 key-value
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    //设置key-value和过期时间
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    //setnx
    public Boolean setnx(String key, Object value, long timeout, TimeUnit timeUnit) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit);
    }

    // 获取 key 对应的 value
    public Object get(String key) {
        Object obj = redisTemplate.opsForValue().get(key);
        return obj;
    }
    public <T> T get(String key, Class<T> clazz) {
        Object obj = redisTemplate.opsForValue().get(key);
        if (obj == null){
            return null;
        }
        return BeanUtil.toBean(obj, clazz);
    }

    // 删除 key
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    // 判断 key 是否存在
    public boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    // 设置过期时间
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        return redisTemplate.expire(key, timeout, timeUnit);
    }

    // 获取过期时间
    public Long getExpire(String key, TimeUnit timeUnit) {
        return redisTemplate.getExpire(key, timeUnit);
    }

    // 递增
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    // 递减
    public Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    // 设置 Hash 值
    public void hset(String key, String hashKey, Object hashValue) {
        redisTemplate.opsForHash().put(key, hashKey, hashValue);
    }

    // 获取 Hash 值
    public <T> T hget(String key, String hashKey, Class<T> clazz) {
        Object obj = redisTemplate.opsForHash().get(key, hashKey);
        if (obj == null){
            return null;
        }
        return BeanUtil.toBean(obj,clazz);
    }

    // 判断 Hash 是否存在
    public boolean hHasKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    // 删除 Hash 值
    public void hdel(String key, String hashKey) {
        redisTemplate.opsForHash().delete(key, hashKey);
    }

    //lua脚本redis操作
    public <T> Object lua(DefaultRedisScript<T> script, List<String> keys) {
        return redisTemplate.execute(script, keys);
    }
    public <T> Object lua(DefaultRedisScript<T> script, List<String> keys, List<String> args) {
        return redisTemplate.execute(script, keys, args);
    }
}