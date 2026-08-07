package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.EquipmentStatus;
import com.hyxy.portalssm.mapper.EquipmentStatusMapper;
import com.hyxy.portalssm.service.EquipmentStatusService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EquipmentStatusServiceImpl implements EquipmentStatusService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final EquipmentStatusMapper equipmentStatusMapper;

    @Override
    public Result getListForPage(int pno, int psize, String statusName, String sortField, String sortType) {
        Page<EquipmentStatus> page = new Page<>(pno, psize);
        LambdaQueryWrapper<EquipmentStatus> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(statusName)) {
            wrapper.like(EquipmentStatus::getStatusName, statusName);
        }
        applySort(wrapper, sortField, sortType);
        equipmentStatusMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public EquipmentStatus selectById(Long id) {
        return equipmentStatusMapper.selectById(id);
    }

    @Override
    public void insert(EquipmentStatus entity) {
        equipmentStatusMapper.insert(entity);
    }

    @Override
    public void update(EquipmentStatus entity) {
        equipmentStatusMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        equipmentStatusMapper.deleteById(id);
    }

    @Override
    public List<EquipmentStatus> selectListAll() {
        return equipmentStatusMapper.selectList(
                new LambdaQueryWrapper<EquipmentStatus>().orderByAsc(EquipmentStatus::getId));
    }

    @Override
    public EquipmentStatus selectByName(String statusName) {
        LambdaQueryWrapper<EquipmentStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentStatus::getStatusName, statusName)
                .last("LIMIT 1");
        return equipmentStatusMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<EquipmentStatus> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(EquipmentStatus::getId);
            } else {
                wrapper.orderByDesc(EquipmentStatus::getId);
            }
        } else if ("statusName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(EquipmentStatus::getStatusName);
            } else {
                wrapper.orderByDesc(EquipmentStatus::getStatusName);
            }
        } else {
            wrapper.orderByAsc(EquipmentStatus::getId);
        }
    }

    private String normalizeSortType(String sortType) {
        if (!StringUtils.hasText(sortType)) {
            return "asc";
        }
        String lower = sortType.toLowerCase();
        return ALLOWED_SORT.contains(lower) ? lower : "asc";
    }
}
