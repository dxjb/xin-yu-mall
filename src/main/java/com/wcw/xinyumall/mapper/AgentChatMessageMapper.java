package com.wcw.xinyumall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wcw.xinyumall.entity.ChatMessageDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgentChatMessageMapper extends BaseMapper<ChatMessageDO> {
     @Insert("insert into tb_chat_message(thread_id, role, content) values(#{threadId}, #{role}, #{content})")
     boolean saveMessage(String threadId, String role, String content);
}
