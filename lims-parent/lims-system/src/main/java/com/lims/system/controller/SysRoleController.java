package com.lims.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lims.common.annotation.AuditLog;
import com.lims.common.annotation.RequirePermission;
import com.lims.common.dto.ApiResponse;
import com.lims.common.dto.PageResult;
import com.lims.domain.entity.Role;
import com.lims.system.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @GetMapping
    @RequirePermission("sys:role:list")
    public ApiResponse<PageResult<Role>> list(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword) {
        Page<Role> result = sysRoleService.page(page, size, keyword);
        return ApiResponse.success(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<Role>> listAll() {
        return ApiResponse.success(sysRoleService.listAll());
    }

    @GetMapping("/{id}")
    @RequirePermission("sys:role:query")
    public ApiResponse<Role> getById(@PathVariable Long id) {
        return ApiResponse.success(sysRoleService.getById(id));
    }

    @PostMapping
    @RequirePermission("sys:role:add")
    @AuditLog(action = "创建角色", entityType = "sys_role")
    public ApiResponse<Void> create(@RequestBody Role role) {
        sysRoleService.create(role);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @RequirePermission("sys:role:edit")
    @AuditLog(action = "编辑角色", entityType = "sys_role")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        sysRoleService.update(role);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("sys:role:delete")
    @AuditLog(action = "删除角色", entityType = "sys_role")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/menus")
    @RequirePermission("sys:role:query")
    public ApiResponse<List<Long>> getRoleMenus(@PathVariable Long id) {
        return ApiResponse.success(sysRoleService.getRoleMenus(id));
    }

    @PutMapping("/{id}/menus")
    @RequirePermission("sys:role:menu")
    @AuditLog(action = "分配角色菜单", entityType = "sys_role")
    public ApiResponse<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return ApiResponse.success();
    }
}