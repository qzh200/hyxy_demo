package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hyxy.portalssm.entity.AssetUsage;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_asset_usage(资产使用记录)】的数据库操作Mapper
 * @createDate 2026-08-05 12:24:30
 * @Entity com.hyxy.portalssm.entity.AssetUsage
 */
public interface AssetUsageMapper extends BaseMapper<AssetUsage> {

    List<AssetUsage> selectJoinInfo(IPage<AssetUsage> page, String assetName, String userName, long assetId, String sortField, String sortType);
}




