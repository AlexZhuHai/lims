package com.lims.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lims.common.exception.BusinessException;
import com.lims.domain.entity.Menu;
import com.lims.domain.entity.RoleMenu;
import com.lims.domain.mapper.MenuMapper;
import com.lims.domain.mapper.RoleMenuMapper;
import com.lims.domain.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final MenuMapper menuMapper;
    private final RoleMenuMapper roleMenuMapper;
    private final UserMapper userMapper;

    public List<Menu> getMenuTree() {
        List<Menu> allMenus = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSortOrder));
        return buildTree(allMenus, 0L);
    }

    public List<Menu> getUserMenus(Long userId) {
        // Check if user has admin role (role_code = 'admin')
        List<String> roles = userMapper.selectRoleCodesByUserId(userId);
        List<Menu> allMenus;
        if (roles.contains("admin")) {
            allMenus = menuMapper.selectList(
                    new LambdaQueryWrapper<Menu>()
                            .in(Menu::getMenuType, 0, 1)
                            .eq(Menu::getHidden, 0)
                            .orderByAsc(Menu::getSortOrder));
        } else {
            allMenus = menuMapper.selectMenusByUserId(userId);
        }
        return buildTree(allMenus, 0L);
    }

    public List<String> getUserPermissions(Long userId) {
        List<String> roles = userMapper.selectRoleCodesByUserId(userId);
        if (roles.contains("admin")) {
            return menuMapper.selectList(new LambdaQueryWrapper<Menu>()
                    .isNotNull(Menu::getPermissionCode)
                    .ne(Menu::getPermissionCode, ""))
                    .stream()
                    .map(Menu::getPermissionCode)
                    .collect(Collectors.toList());
        }
        return userMapper.selectPermissionsByUserId(userId);
    }

    private List<Menu> buildTree(List<Menu> allMenus, Long parentId) {
        List<Menu> tree = new ArrayList<>();
        for (Menu menu : allMenus) {
            if (Objects.equals(menu.getParentId(), parentId)) {
                menu.setChildren(buildTree(allMenus, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }

    public Menu getById(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) throw new BusinessException("菜单不存在");
        return menu;
    }

    @Transactional
    public void create(Menu menu) {
        if (menu.getParentId() == null) menu.setParentId(0L);
        if (menu.getHidden() == null) menu.setHidden(0);
        if (menu.getMenuType() == null) menu.setMenuType(1);
        menuMapper.insert(menu);
    }

    @Transactional
    public void update(Menu menu) {
        Menu existing = menuMapper.selectById(menu.getId());
        if (existing == null) throw new BusinessException("菜单不存在");
        menuMapper.updateById(menu);
    }

    @Transactional
    public void delete(Long id) {
        // Check children
        long childCount = menuMapper.selectCount(new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id));
        if (childCount > 0) throw new BusinessException("存在子菜单，无法删除");
        menuMapper.deleteById(id);
        // Clean up role-menu associations
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getMenuId, id));
    }
}