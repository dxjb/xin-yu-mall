package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.StockDeductLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

public interface StockDeductLogMapper extends BaseMapper<StockDeductLogDO> {
    @Update("update stock_deduct_log set try_count=try_count+1 where deduct_no = #{deductNo} and status = 0 and try_count<20")
    Integer deductLock(String deductNo);
    @Update("update stock_deduct_log set status = 1 where deduct_no=#{deductNo} and status = 0")
    Integer deductSuccess(String deductNo);
    @Select("select * from stock_deduct_log where deduct_no=#{deductNo}")
    StockDeductLogDO selectDO(String deductNo);
    @Select("select deduct_no from stock_deduct_log where status = 0 and update_time<#{experiedTime} limit #{limit}")
    List<String> getFailLog(LocalDateTime experiedTime, Long  limit);
    @Delete("delete from stock_deduct_log where status = 1")
    Integer deleteSuccessLog();
    @Select("select message_body from stock_deduct_log where deduct_no=#{deductNo}")
    String selectMessageBodyByNo(String deductNo);
    @Select("select deduct_no from stock_deduct_log where status = 0 and try_count>=20 limit #{limit}")
    List<String> getHighFailureLog(Long limit);
    @Update("update stock_deduct_log set status = 3 where deduct_no = #{deductNo} and status = 0")
    Integer manualDeduct(String deductNo);
}
