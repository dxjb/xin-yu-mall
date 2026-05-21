package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<ProductDO> {
    @Update("update tb_product set stock = stock - #{count} where id = #{id} and stock>=#{count}")
    boolean deductStock(Long id, Integer count);
    @Update("update tb_product set stock = stock + #{count} where id = #{id}")
    boolean releaseStock(Long id, Integer count);
    @Select("select stock from tb_product where id=#{id} and deleted=0")
    Integer getStock(Long id);
    @Select("select id from tb_product where id>#{cursor} limit #{size}")
    List<Long> getIds(Integer cursor, Integer size);
    @Select("select * from tb_product")
    List<ProductDO> getProducts();
}
