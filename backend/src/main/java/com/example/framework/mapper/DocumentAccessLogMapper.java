package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.DocumentAccessLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentAccessLogMapper extends BaseMapper<DocumentAccessLog> {
}
