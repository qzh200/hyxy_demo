package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.AssetType;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_asset_type】的数据库操作Service
 * @createDate 2026-08-04 14:21:05
 */
public interface AssetTypeService extends IService<AssetType> {

    Result getListForPage(int pno, int psize, String assetTypeName, String sortField, String sortType);

    AssetType selectById(Long id);

    void insert(AssetType assetType);

    void update(AssetType assetType);

    void deleteById(Long id);

    AssetType selectByName(String assetTypeName);
}
