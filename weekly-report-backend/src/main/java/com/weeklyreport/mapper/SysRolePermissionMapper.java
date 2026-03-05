package com.weeklyreport.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRolePermissionMapper {
    int deleteByRoleId(@Param("roleId") Long roleId);

    int insert(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    int insertBatch(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);
}
