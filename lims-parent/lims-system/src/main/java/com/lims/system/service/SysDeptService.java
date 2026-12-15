package com.lims.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lims.common.exception.BusinessException;
import com.lims.domain.entity.Dept;
import com.lims.domain.mapper.DeptMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SysDeptService {

    private final DeptMapper deptMapper;

    public List<Dept> getDeptTree() {
        List<Dept> all = deptMapper.selectList(
                new LambdaQueryWrapper<Dept>().orderByAsc(Dept::getSortOrder));
        return buildTree(all, 0L);
    }

    private List<Dept> buildTree(List<Dept> all, Long parentId) {
        List<Dept> tree = new ArrayList<>();
        for (Dept dept : all) {
            if (Objects.equals(dept.getParentId(), parentId)) {
                dept.setChildren(buildTree(all, dept.getId()));
                tree.add(dept);
            }
        }
        return tree;
    }

    public Dept getById(Long id) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) throw new BusinessException("部门不存在");
        return dept;
    }

    @Transactional
    public void create(Dept dept) {
        if (dept.getParentId() == null) dept.setParentId(0L);
        dept.setStatus(1);
        deptMapper.insert(dept);
    }

    @Transactional
    public void update(Dept dept) {
        deptMapper.updateById(dept);
    }

    @Transactional
    public void delete(Long id) {
        long childCount = deptMapper.selectCount(new LambdaQueryWrapper<Dept>().eq(Dept::getParentId, id));
        if (childCount > 0) throw new BusinessException("存在子部门，无法删除");
        deptMapper.deleteById(id);
    }
}