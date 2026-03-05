package com.weeklyreport.service;

import com.weeklyreport.entity.SysPermission;
import com.weeklyreport.mapper.SysPermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysPermissionService {

    private final SysPermissionMapper sysPermissionMapper;

    /** 树形列表，用于角色配置权限 */
    public List<SysPermission> listTree() {
        List<SysPermission> all = sysPermissionMapper.selectAll();
        return buildTree(all, 0L);
    }

    private List<SysPermission> buildTree(List<SysPermission> list, Long parentId) {
        return list.stream()
                .filter(p -> (parentId == 0 && (p.getParentId() == null || p.getParentId() == 0))
                        || (p.getParentId() != null && p.getParentId().equals(parentId)))
                .peek(p -> p.setChildren(buildTree(list, p.getId())))
                .collect(Collectors.toList());
    }

    /** 扁平列表 */
    public List<SysPermission> listAll() {
        return sysPermissionMapper.selectAll();
    }
}
