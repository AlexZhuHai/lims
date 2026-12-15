package com.lims.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lims.common.annotation.RequirePermission;
import com.lims.common.dto.ApiResponse;
import com.lims.common.dto.PageResult;
import com.lims.domain.entity.AuditLogEntity;
import com.lims.system.service.SysAuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/sys/audit-log")
@RequiredArgsConstructor
public class SysAuditLogController {

    private final SysAuditLogService sysAuditLogService;

    @GetMapping
    @RequirePermission("sys:audit:list")
    public ApiResponse<PageResult<AuditLogEntity>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(required = false) String action) {
        Page<AuditLogEntity> result = sysAuditLogService.page(page, size, operatorName, startTime, endTime, action);
        return ApiResponse.success(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }
}