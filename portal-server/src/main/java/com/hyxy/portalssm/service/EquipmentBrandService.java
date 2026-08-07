package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.EquipmentBrand;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface EquipmentBrandService extends IService<EquipmentBrand> {

    Result getListForPage(int pno, int psize, String brandName, String sortField, String sortType);

    EquipmentBrand selectById(Long id);

    void insert(EquipmentBrand entity);

    void update(EquipmentBrand entity);

    void deleteById(Long id);

    List<EquipmentBrand> selectListAll();

    EquipmentBrand selectByName(String brandName);
}
