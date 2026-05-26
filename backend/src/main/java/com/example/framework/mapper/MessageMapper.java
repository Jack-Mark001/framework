package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.Message;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站内消息Mapper接口
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
