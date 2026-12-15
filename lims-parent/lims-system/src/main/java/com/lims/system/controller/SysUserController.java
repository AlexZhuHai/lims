package com.lims.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lims.common.annotation.AuditLog;
import com.lims.common.annotation.RequirePermission;
import com.lims.common.dto.ApiResponse;
import com.lims.common.dto.PageResult;
import com.lims.domain.entity.User;
import com.lims.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping
    @RequirePermission("sys:user:list")
    public ApiResponse<PageResult<User>> list(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long deptId,
                                               @RequestParam(required = false) Integer status) {
        Page<User> result = sysUserService.page(page, size, keyword, deptId, status);
        return ApiResponse.success(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @GetMapping("/{id}")
    @RequirePermission("sys:user:query")
    public ApiResponse<User> getById(@PathVariable Long id) {
        return ApiResponse.success(sysUserService.getById(id));
    }

    @PostMapping
    @RequirePermission("sys:user:add")
    @AuditLog(action = "创建用户", entityType = "sys_user")
    public ApiResponse<Void> create(@RequestBody User user) {
        sysUserService.create(user);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @RequirePermission("sys:user:edit")
    @AuditLog(action = "编辑用户", entityType = "sys_user")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        sysUserService.update(user);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("sys:user:delete")
    @AuditLog(action = "删除用户", entityType = "sys_user")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/roles")
    @RequirePermission("sys:user:query")
    public ApiResponse<List<Long>> getUserRoles(@PathVariable Long id) {
        return ApiResponse.success(sysUserService.getUserRoles(id));
    }

    @PutMapping("/{id}/roles")
    @RequirePermission("sys:user:role")
    @AuditLog(action = "分配用户角色", entityType = "sys_user")
    public ApiResponse<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(id, roleIds);
        return ApiResponse.success();
    }
}