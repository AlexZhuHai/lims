package com.lims.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lims.domain.entity.Dept;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeptMapper extends BaseMapper<Dept> {
}