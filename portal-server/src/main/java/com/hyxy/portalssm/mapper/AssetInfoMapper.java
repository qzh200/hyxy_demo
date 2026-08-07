package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hyxy.portalssm.entity.AssetInfo;
import org.apache.ibatis.annotations.Param;

/**
 * @author Administrator
 * @description 针对表【t_asset_info(资产信息)】的数据库操作Mapper
 * @createDate 2026-08-05 08:57:17
 * @Entity com.hyxy.portalssm.entity.AssetInfo
 */
public interface AssetInfoMapper extends BaseMapper<AssetInfo> {
    IPage<AssetInfo> selectJoin(IPage<AssetInfo> page,
                                @Param("assetName") String assetName,
                                @Param("assetNo") String assetNo,
                                @Param("assetTypeId") long assetTypeId,
                                @Param("assetStatusId") long assetStatusId,
                                @Param("sortField") String sortField,
                                @Param("sortType") String sortType);

    AssetInfo getJoinInfo(long id);

}




