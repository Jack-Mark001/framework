package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.DocumentFingerprint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文档指纹Mapper接口
 */
@Mapper
public interface DocumentFingerprintMapper extends BaseMapper<DocumentFingerprint> {
}
