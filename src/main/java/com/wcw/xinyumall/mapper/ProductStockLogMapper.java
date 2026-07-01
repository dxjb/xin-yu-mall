package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.ProductStockLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ProductStockLogMapper extends BaseMapper<ProductStockLogDO> {
    //获取行锁防止数据不一致
    @Select("select * from product_stock_log where product_id = #{productId} and status=0 for update")
    List<ProductStockLogDO> listById(Long productId);
    @Delete("delete from product_stock_log where status=1 and update_time<#{expiredTime}")
    void clearSuccessLog(LocalDateTime expiredTime);
}
