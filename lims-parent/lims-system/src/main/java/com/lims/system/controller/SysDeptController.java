package com.lims.system.controller;

import com.lims.common.annotation.AuditLog;
import com.lims.common.annotation.RequirePermission;
import com.lims.common.dto.ApiResponse;
import com.lims.domain.entity.Dept;
import com.lims.system.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @GetMapping("/tree")
    @RequirePermission("sys:dept:list")
    public ApiResponse<List<Dept>> getTree() {
        return ApiResponse.success(sysDeptService.getDeptTree());
    }

    @GetMapping("/{id}")
    @RequirePermission("sys:dept:query")
    public ApiResponse<Dept> getById(@PathVariable Long id) {
        return ApiResponse.success(sysDeptService.getById(id));
    }

    @PostMapping
    @RequirePermission("sys:dept:add")
    @AuditLog(action = "创建部门", entityType = "sys_dept")
    public ApiResponse<Void> create(@RequestBody Dept dept) {
        sysDeptService.create(dept);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @RequirePermission("sys:dept:edit")
    @AuditLog(action = "编辑部门", entityType = "sys_dept")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Dept dept) {
        dept.setId(id);
        sysDeptService.update(dept);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @RequirePermission("sys:dept:delete")
    @AuditLog(action = "删除部门", entityType = "sys_dept")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysDeptService.delete(id);
        return ApiResponse.success();
    }
}