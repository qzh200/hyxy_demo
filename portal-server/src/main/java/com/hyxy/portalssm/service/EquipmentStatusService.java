package com.hyxy.portalssm.service;

import com.hyxy.portalssm.entity.EquipmentStatus;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface EquipmentStatusService {

    Result getListForPage(int pno, int psize, String statusName, String sortField, String sortType);

    EquipmentStatus selectById(Long id);

    void insert(EquipmentStatus entity);

    void update(EquipmentStatus entity);

    void deleteById(Long id);

    List<EquipmentStatus> selectListAll();

    EquipmentStatus selectByName(String statusName);
}
