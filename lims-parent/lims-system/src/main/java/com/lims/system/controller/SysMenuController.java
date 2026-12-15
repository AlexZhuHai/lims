package com.lims.system.controller;

import com.lims.common.annotation.AuditLog;
import com.lims.common.annotation.RequirePermission;
import com.lims.common.dto.ApiResponse;
import com.lims.domain.entity.Menu;
import com.lims.system.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @GetMapping("/tree")
    @RequirePermission("sys:menu:list")
    public ApiResponse<List<Menu>> getTree() {
        return ApiResponse.success(sysMenuService.getMenuTree());
    }

    @GetMapping("/{id}")
    @RequirePermission("sys:menu:query")
    public ApiResponse<Menu> getById(@PathVariable Long id) {
        return ApiResponse.success(sysMenuService.getById(id));
    }

    @PostMapping
    @RequirePermission("sys:menu:add")
    @AuditLog(action = "创建菜单", entityType = "sys_menu")
    public ApiResponse<Void> create(@RequestBody Menu menu) {
        sysMenuService.create(menu);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @RequirePermission("sys:menu:edit")
    @AuditLog(action = "编辑菜单", entityType = "sys_menu")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Menu menu) {
        menu.setId(id);
        sysMenuService.update(menu);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("sys:menu:delete")
    @AuditLog(action = "删除菜单", entityType = "sys_menu")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return ApiResponse.success();
    }
}