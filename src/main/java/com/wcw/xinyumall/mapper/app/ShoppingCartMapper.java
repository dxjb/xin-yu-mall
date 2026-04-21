package com.wcw.xinyumall.mapper.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.pojo.ShoppingCartDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Mapper
@Repository("appShoppingCartMapper")
public interface ShoppingCartMapper extends BaseMapper<ShoppingCartDO> {
    @Select("select ifnull(sum(product_price*count),0) from tb_shopping_cart where user_id=#{userId} and selected=1")
    BigDecimal summaryCart(Long userId);
}
