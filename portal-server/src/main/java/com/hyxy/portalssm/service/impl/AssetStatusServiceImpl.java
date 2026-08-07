package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.AssetStatus;
import com.hyxy.portalssm.mapper.AssetStatusMapper;
import com.hyxy.portalssm.service.AssetStatusService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AssetStatusServiceImpl extends ServiceImpl<AssetStatusMapper, AssetStatus> implements AssetStatusService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final AssetStatusMapper assetStatusMapper;

    @Override
    public Result getListForPage(int pno, int psize, String assetStatusName, String sortField, String sortType) {
        Page<AssetStatus> page = new Page<>(pno, psize);
        LambdaQueryWrapper<AssetStatus> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(assetStatusName)) {
            wrapper.like(AssetStatus::getAssetStatusName, assetStatusName);
        }
        applySort(wrapper, sortField, sortType);
        assetStatusMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public AssetStatus selectById(Long id) {
        return assetStatusMapper.selectById(id);
    }

    @Override
    public void insert(AssetStatus entity) {
        assetStatusMapper.insert(entity);
    }

    @Override
    public void update(AssetStatus entity) {
        assetStatusMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        assetStatusMapper.deleteById(id);
    }

    @Override
    public java.util.List<AssetStatus> selectListAll() {
        return assetStatusMapper.selectList(new LambdaQueryWrapper<AssetStatus>().orderByAsc(AssetStatus::getId));
    }

    @Override
    public AssetStatus selectByName(String assetStatusName) {
        LambdaQueryWrapper<AssetStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetStatus::getAssetStatusName, assetStatusName)
                .last("LIMIT 1");
        return assetStatusMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<AssetStatus> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(AssetStatus::getId);
            } else {
                wrapper.orderByDesc(AssetStatus::getId);
            }
        } else if ("assetStatusName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(AssetStatus::getAssetStatusName);
            } else {
                wrapper.orderByDesc(AssetStatus::getAssetStatusName);
            }
        } else {
            wrapper.orderByAsc(AssetStatus::getId);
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
