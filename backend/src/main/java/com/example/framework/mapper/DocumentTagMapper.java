package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.DocumentTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文档标签Mapper接口
 */
@Mapper
public interface DocumentTagMapper extends BaseMapper<DocumentTag> {
}
