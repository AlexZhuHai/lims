package com.lims.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lims.common.exception.BusinessException;
import com.lims.domain.entity.Role;
import com.lims.domain.entity.RoleMenu;
import com.lims.domain.mapper.RoleMapper;
import com.lims.domain.mapper.RoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    public Page<Role> page(int page, int size, String keyword) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Role::getRoleName, keyword).or().like(Role::getRoleCode, keyword);
        }
        wrapper.orderByDesc(Role::getCreatedAt);
        return roleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Role> listAll() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>().eq(Role::getStatus, 1));
    }

    public Role getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) throw new BusinessException("角色不存在");
        return role;
    }

    @Transactional
    public void create(Role role) {
        if (roleMapper.selectCount(new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, role.getRoleCode())) > 0) {
            throw new BusinessException("角色编码已存在");
        }
        role.setStatus(1);
        roleMapper.insert(role);
    }

    @Transactional
    public void update(Role role) {
        Role existing = roleMapper.selectById(role.getId());
        if (existing == null) throw new BusinessException("角色不存在");
        role.setRoleCode(null); // code is immutable
        roleMapper.updateById(role);
    }

    @Transactional
    public void delete(Long id) {
        roleMapper.deleteById(id);
        roleMenuMapper.deleteByRoleId(id);
    }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }

    public List<Long> getRoleMenus(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}