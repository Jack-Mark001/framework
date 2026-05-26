package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.OcrText;
import org.apache.ibatis.annotations.Mapper;

/**
 * OCR文本Mapper接口
 */
@Mapper
public interface OcrTextMapper extends BaseMapper<OcrText> {
}
