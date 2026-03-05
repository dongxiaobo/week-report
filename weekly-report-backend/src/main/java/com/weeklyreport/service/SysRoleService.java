package com.weeklyreport.service;

import com.weeklyreport.entity.SysRole;
import com.weeklyreport.mapper.SysPermissionMapper;
import com.weeklyreport.mapper.SysRoleMapper;
import com.weeklyreport.mapper.SysRolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    public List<SysRole> listAll() {
        List<SysRole> list = sysRoleMapper.selectAll();
        list.forEach(r -> r.setPermissionIds(sysPermissionMapper.selectPermissionIdsByRoleId(r.getId())));
        return list;
    }

    public SysRole getById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role != null) {
            role.setPermissionIds(sysPermissionMapper.selectPermissionIdsByRoleId(id));
        }
        return role;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysRole save(SysRole role) {
        if (role.getId() == null) {
            sysRoleMapper.insert(role);
        } else {
            sysRoleMapper.update(role);
            sysRolePermissionMapper.deleteByRoleId(role.getId());
        }
        if (role.getPermissionIds() != null && !role.getPermissionIds().isEmpty()) {
            sysRolePermissionMapper.insertBatch(role.getId(), role.getPermissionIds());
        }
        return role;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysRolePermissionMapper.deleteByRoleId(id);
        sysRoleMapper.deleteById(id);
    }
}
