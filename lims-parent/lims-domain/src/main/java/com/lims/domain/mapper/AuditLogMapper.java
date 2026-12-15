package com.lims.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lims.domain.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLogEntity> {
}