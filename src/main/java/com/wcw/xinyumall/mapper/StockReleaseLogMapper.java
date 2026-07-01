package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.StockReleaseLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

public interface StockReleaseLogMapper extends BaseMapper<StockReleaseLogDO> {
    @Update("update stock_release_log set try_count=try_count+1,status=2 where release_no = #{releaseNo} and status = 0 and try_count<20")
    Integer releaseLock(String releaseNo);
    @Update("update stock_release_log set status = 1 where release_no=#{releaseNo} and status = 2")
    Integer releaseSuccess(String releaseNo);
    @Select("select * from stock_release_log where release_no=#{releaseNo}")
    StockReleaseLogDO selectDO(String releaseNo);
    @Select("select release_no from stock_release_log where status in (0,2) and update_time<#{experiedTime} limit #{limit}")
    List<String> getFailLog(LocalDateTime experiedTime, Long  limit);
    @Update("update stock_release_log set status = 0 where release_no=#{releaseNo}")
    Integer restoreFailLog(String releaseNo);
    @Delete("delete from stock_release_log where status = 1 and update_time<#{expiredTime}")
    Integer deleteSuccessLog(LocalDateTime expiredTime);
    @Select("select message_body from stock_release_log where release_no=#{releaseNo}")
    String selectMessageBodyByNo(String releaseNo);
    @Select("select release_no from stock_release_log where status = 0 and try_count>=20 limit #{limit}")
    List<String> getHighFailureLog(Long limit);
    @Update("update stock_release_log set status = 3 where release_no = #{releaseNo} and status = 0")
    Integer manualRelease(String releaseNo);
}
