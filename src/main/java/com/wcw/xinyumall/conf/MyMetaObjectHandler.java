package com.wcw.xinyumall.conf;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        this.setFieldValByName("createTime", LocalDateTime.now(), metaObject);
        this.setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
        this.setFieldValByName("deleted", 0, metaObject);
        this.setFieldValByName("status", 1, metaObject);
        this.setFieldValByName("gender", 2, metaObject);
        this.setFieldValByName("categoryId", 999L, metaObject);
        this.setFieldValByName("stock", 0L, metaObject);
        this.setFieldValByName("sales", 0L, metaObject);
        this.setFieldValByName("sort", 0, metaObject);
        this.setFieldValByName("selected",1, metaObject);
        this.setFieldValByName("orderStatus" ,0, metaObject);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
    }
}
