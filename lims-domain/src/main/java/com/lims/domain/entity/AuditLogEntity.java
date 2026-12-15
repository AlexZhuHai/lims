package com.lims.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_audit_log")
public class AuditLogEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String entityType;
    private Long entityId;
    private String action;
    @TableField("old_value")
    private String oldValue;
    @TableField("new_value")
    private String newValue;
    private Long operatorId;
    private String operatorName;
    private String ipAddress;
    private String requestUrl;
    private String requestMethod;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}