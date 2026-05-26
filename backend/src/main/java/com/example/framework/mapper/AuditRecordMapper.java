package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.AuditRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核记录 Mapper 接口
 */
@Mapper
public interface AuditRecordMapper extends BaseMapper<AuditRecord> {
}
