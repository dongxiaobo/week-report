package com.weeklyreport.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper {
    int deleteByUserId(@Param("userId") Long userId);

    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    int insertBatch(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);
}
