package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.AssetType;
import com.hyxy.portalssm.mapper.AssetTypeMapper;
import com.hyxy.portalssm.service.AssetTypeService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

/**
 * @author Administrator
 * @description 针对表【t_asset_type】的数据库操作Service实现
 * @createDate 2026-08-04 14:21:05
 */
@Service
@RequiredArgsConstructor
public class AssetTypeServiceImpl extends ServiceImpl<AssetTypeMapper, AssetType>
        implements AssetTypeService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final AssetTypeMapper assetTypeMapper;

    @Override
    public Result getListForPage(int pno, int psize, String assetTypeName, String sortField, String sortType) {
        Page<AssetType> page = new Page<>(pno, psize);
        LambdaQueryWrapper<AssetType> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(assetTypeName)) {
            wrapper.like(AssetType::getAssetTypeName, assetTypeName);
        }
        applySort(wrapper, sortField, sortType);
        assetTypeMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public AssetType selectById(Long id) {
        return assetTypeMapper.selectById(id);
    }

    @Override
    public void insert(AssetType assetType) {
        assetTypeMapper.insert(assetType);
    }

    @Override
    public void update(AssetType assetType) {
        assetTypeMapper.updateById(assetType);
    }

    @Override
    public void deleteById(Long id) {
        assetTypeMapper.deleteById(id);
    }

    @Override
    public AssetType selectByName(String assetTypeName) {
        LambdaQueryWrapper<AssetType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetType::getAssetTypeName, assetTypeName)
                .last("LIMIT 1");
        return assetTypeMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<AssetType> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(AssetType::getId);
            } else {
                wrapper.orderByDesc(AssetType::getId);
            }
        } else if ("assetStatusName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(AssetType::getAssetTypeName);
            } else {
                wrapper.orderByDesc(AssetType::getAssetTypeName);
            }
        } else {
            wrapper.orderByAsc(AssetType::getId);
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




