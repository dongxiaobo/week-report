package com.weeklyreport.mapper;

import com.weeklyreport.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysPermissionMapper {
    List<SysPermission> selectAll();

    List<SysPermission> selectByParentId(@Param("parentId") Long parentId);

    SysPermission selectById(@Param("id") Long id);

    List<SysPermission> selectByIds(@Param("ids") List<Long> ids);

    /** 查询角色拥有的权限ID列表 */
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /** 查询用户拥有的权限编码列表（通过角色） */
    List<String> selectCodesByUserId(@Param("userId") Long userId);
}
