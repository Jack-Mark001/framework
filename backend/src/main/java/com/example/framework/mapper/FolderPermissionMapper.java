package com.example.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.framework.entity.FolderPermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件夹权限Mapper接口
 */
@Mapper
public interface FolderPermissionMapper extends BaseMapper<FolderPermission> {
}
