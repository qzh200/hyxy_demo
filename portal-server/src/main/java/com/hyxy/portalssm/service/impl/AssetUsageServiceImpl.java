package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.AssetUsage;
import com.hyxy.portalssm.mapper.AssetUsageMapper;
import com.hyxy.portalssm.service.AssetUsageService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_asset_usage(资产使用记录)】的数据库操作Service实现
 * @createDate 2026-08-05 12:24:30
 */
@Service
@RequiredArgsConstructor
public class AssetUsageServiceImpl extends ServiceImpl<AssetUsageMapper, AssetUsage>
        implements AssetUsageService {
    private final AssetUsageMapper assetUsageMapper;

    @Override
    public void update(AssetUsage assetUsage) {
        assetUsageMapper.updateById(assetUsage);
    }

    @Override
    public Result listPage(Integer pno, Integer psize, String assetName, String userName, long assetId, String sortField, String sortType) {
        IPage<AssetUsage> page = new Page<>(pno, psize);
        List<AssetUsage> list = assetUsageMapper.selectJoinInfo(page, assetName, userName, assetId, sortField, sortType);
        return new Result(200, list, "查询成功", page.getTotal());
    }

    @Override
    public int countByAssetId(long id) {
        LambdaQueryWrapper<AssetUsage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetUsage::getAssetId, id);
        return assetUsageMapper.selectList(wrapper).size();
    }

    @Override
    public AssetUsage selectById(Long id) {
        return assetUsageMapper.selectById(id);
    }

    @Override
    public AssetUsage selectUse(AssetUsage assetUsage) {
        LambdaQueryWrapper<AssetUsage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetUsage::getAssetId, assetUsage.getAssetId())
                .between(AssetUsage::getStartTime, assetUsage.getStartTime(), assetUsage.getEndTime())
                .or()
                .between(AssetUsage::getEndTime, assetUsage.getStartTime(), assetUsage.getEndTime())
                .last("LIMIT 1");
        return assetUsageMapper.selectOne(wrapper);
    }

    @Override
    public AssetUsage getByAssetId(long id) {
        LambdaQueryWrapper<AssetUsage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssetUsage::getAssetId, id)
                .last("LIMIT 1");
        return assetUsageMapper.selectOne(wrapper);
    }
}




