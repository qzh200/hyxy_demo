package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.EquipmentBrand;
import com.hyxy.portalssm.mapper.EquipmentBrandMapper;
import com.hyxy.portalssm.service.EquipmentBrandService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EquipmentBrandServiceImpl extends ServiceImpl<EquipmentBrandMapper, EquipmentBrand> implements EquipmentBrandService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final EquipmentBrandMapper equipmentBrandMapper;

    @Override
    public Result getListForPage(int pno, int psize, String brandName, String sortField, String sortType) {
        Page<EquipmentBrand> page = new Page<>(pno, psize);
        LambdaQueryWrapper<EquipmentBrand> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(brandName)) {
            wrapper.like(EquipmentBrand::getBrandName, brandName);
        }
        applySort(wrapper, sortField, sortType);
        equipmentBrandMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public EquipmentBrand selectById(Long id) {
        return equipmentBrandMapper.selectById(id);
    }

    @Override
    public void insert(EquipmentBrand entity) {
        equipmentBrandMapper.insert(entity);
    }

    @Override
    public void update(EquipmentBrand entity) {
        equipmentBrandMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        equipmentBrandMapper.deleteById(id);
    }

    @Override
    public List<EquipmentBrand> selectListAll() {
        return equipmentBrandMapper.selectList(
                new LambdaQueryWrapper<EquipmentBrand>().orderByAsc(EquipmentBrand::getId));
    }

    @Override
    public EquipmentBrand selectByName(String brandName) {
        LambdaQueryWrapper<EquipmentBrand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EquipmentBrand::getBrandName, brandName).last("LIMIT 1");
        return equipmentBrandMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<EquipmentBrand> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(EquipmentBrand::getId);
            } else {
                wrapper.orderByDesc(EquipmentBrand::getId);
            }
        } else if ("brandName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(EquipmentBrand::getBrandName);
            } else {
                wrapper.orderByDesc(EquipmentBrand::getBrandName);
            }
        } else {
            wrapper.orderByAsc(EquipmentBrand::getId);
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
