package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.DocumentSummary;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文档摘要Mapper接口
 */
@Mapper
public interface DocumentSummaryMapper extends BaseMapper<DocumentSummary> {
}
