package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.OrderDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<OrderDO> {
    @Select("select order_status from tb_order where order_no = #{orderNo} and deleted=0")
    Integer getOrderStatus(String orderNo);
    @Select("select order_no from tb_order where order_status=0 and expire_time<=#{now} limit #{limit}")
    List<String> getExpireOrder(LocalDateTime now, Integer limit);
}
