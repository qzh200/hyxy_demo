package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.AssetInfo;
import com.hyxy.portalssm.mapper.AssetInfoMapper;
import com.hyxy.portalssm.service.AssetInfoService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_asset_info(资产信息)】的数据库操作Service实现
 * @createDate 2026-08-05 08:57:17
 */
@Service
@RequiredArgsConstructor
public class AssetInfoServiceImpl extends ServiceImpl<AssetInfoMapper, AssetInfo>
        implements AssetInfoService {
    private final AssetInfoMapper assetInfoMapper;

    @Override
    public Result getListForPage(int pno, int psize, String assetName, String assetNo, long assetTypeId, long assetStatusId, String sortField, String sortType) {
        Page<AssetInfo> page = new Page<>(pno, psize);
        IPage<AssetInfo> resultPage = assetInfoMapper.selectJoin(page, assetName, assetNo, assetTypeId, assetStatusId, sortField, sortType);
        return new Result(200, resultPage.getRecords(), "查询成功", resultPage.getTotal());
    }

    @Override
    public void update(AssetInfo entity) {
        assetInfoMapper.updateById(entity);
    }

    @Override
    public AssetInfo getJoinInfo(long id) {
        return assetInfoMapper.getJoinInfo(id);
    }

    @Override
    public Long countByStatusId(Long id) {
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssetInfo::getAssetStatusId, id);
        return assetInfoMapper.selectCount(queryWrapper);
    }

    @Override
    public Long countByTypeId(Long id) {
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssetInfo::getAssetTypeId, id);
        return assetInfoMapper.selectCount(queryWrapper);
    }

    @Override
    public AssetInfo getByAssetNo(String assetNo) {
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssetInfo::getAssetNo, assetNo)
                .last("LIMIT 1");
        return assetInfoMapper.selectOne(queryWrapper);
    }

}




