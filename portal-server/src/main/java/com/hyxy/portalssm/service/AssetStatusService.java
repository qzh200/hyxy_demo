package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.AssetStatus;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface AssetStatusService extends IService<AssetStatus> {

    Result getListForPage(int pno, int psize, String assetStatusName, String sortField, String sortType);

    AssetStatus selectById(Long id);

    void insert(AssetStatus entity);

    void update(AssetStatus entity);

    void deleteById(Long id);

    List<AssetStatus> selectListAll();

    AssetStatus selectByName(String assetStatusName);
}
