package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.ChatSessionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgentChatSessionMapper extends BaseMapper<ChatSessionDO> {
}
