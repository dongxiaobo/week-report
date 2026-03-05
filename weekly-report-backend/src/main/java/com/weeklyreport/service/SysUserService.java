package com.weeklyreport.service;

import com.weeklyreport.entity.SysRole;
import com.weeklyreport.entity.SysUser;
import com.weeklyreport.mapper.SysUserMapper;
import com.weeklyreport.mapper.SysUserRoleMapper;
import com.weeklyreport.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;

    public List<SysUser> list(String username) {
        List<SysUser> list = sysUserMapper.selectList(username);
        list.forEach(u -> {
            u.setPassword(null);
            u.setRoles(sysRoleMapper.selectByUserId(u.getId()));
        });
        return list;
    }

    public SysUser getById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
            List<SysRole> roles = sysRoleMapper.selectByUserId(id);
            user.setRoles(roles);
        }
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public SysUser save(SysUser user, List<Long> roleIds) {
        if (user.getId() == null) {
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                user.setPassword("123456"); // 默认密码
            }
            if (user.getStatus() == null) {
                user.setStatus(1);
            }
            sysUserMapper.insert(user);
        } else {
            SysUser exist = sysUserMapper.selectById(user.getId());
            if (exist == null) {
                throw new IllegalArgumentException("用户不存在");
            }
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                user.setPassword(exist.getPassword());
            }
            sysUserMapper.update(user);
            sysUserRoleMapper.deleteByUserId(user.getId());
        }
        if (roleIds != null && !roleIds.isEmpty()) {
            sysUserRoleMapper.insertBatch(user.getId(), roleIds);
        }
        user.setPassword(null);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysUserRoleMapper.deleteByUserId(id);
        sysUserMapper.deleteById(id);
    }
}
