package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.AssetInfo;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_asset_info(资产信息)】的数据库操作Service
 * @createDate 2026-08-05 08:57:17
 */
public interface AssetInfoService extends IService<AssetInfo> {


    Result getListForPage(int pno, int psize, String assetName, String assetNo, long assetTypeId, long assetStatusId, String sortField, String sortType);

    void update(AssetInfo entity);

    AssetInfo getJoinInfo(long id);

    Long countByStatusId(Long id);

    Long countByTypeId(Long id);

    AssetInfo getByAssetNo(String assetNo);
}
