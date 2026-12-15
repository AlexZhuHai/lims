package com.lims.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lims.domain.entity.AuditLogEntity;
import com.lims.domain.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SysAuditLogService {

    private final AuditLogMapper auditLogMapper;

    public Page<AuditLogEntity> page(int page, int size, String operatorName,
                                      LocalDateTime startTime, LocalDateTime endTime,
                                      String action) {
        LambdaQueryWrapper<AuditLogEntity> wrapper = new LambdaQueryWrapper<>();
        if (operatorName != null && !operatorName.isEmpty()) {
            wrapper.like(AuditLogEntity::getOperatorName, operatorName);
        }
        if (startTime != null) wrapper.ge(AuditLogEntity::getCreatedAt, startTime);
        if (endTime != null) wrapper.le(AuditLogEntity::getCreatedAt, endTime);
        if (action != null && !action.isEmpty()) wrapper.eq(AuditLogEntity::getAction, action);
        wrapper.orderByDesc(AuditLogEntity::getCreatedAt);
        return auditLogMapper.selectPage(new Page<>(page, size), wrapper);
    }
}