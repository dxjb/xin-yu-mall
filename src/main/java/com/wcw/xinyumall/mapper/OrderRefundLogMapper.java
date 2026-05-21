package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.OrderRefundLogDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderRefundLogMapper extends BaseMapper<OrderRefundLogDO> {
    @Select("select * from order_refund_log where status = #{status} limit #{limit}")
    List<OrderRefundLogDO> selectByStatus(Integer status,Integer limit);
}
