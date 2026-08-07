package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.AssetUsage;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_asset_usage(资产使用记录)】的数据库操作Service
 * @createDate 2026-08-05 12:24:30
 */
public interface AssetUsageService extends IService<AssetUsage> {

    void update(AssetUsage assetUsage);

    Result listPage(Integer pno, Integer psize, String assetName, String userName, long assetId, String sortField, String sortType);

    int countByAssetId(long id);

    AssetUsage selectById(Long id);

    AssetUsage selectUse(AssetUsage assetUsage);

    AssetUsage getByAssetId(long id);
}
