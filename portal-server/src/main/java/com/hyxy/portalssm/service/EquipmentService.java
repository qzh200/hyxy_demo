package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Equipment;
import com.hyxy.portalssm.util.Result;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_equipment】的数据库操作Service
 * @createDate 2026-08-04 19:05:16
 */
public interface EquipmentService extends IService<Equipment> {

    List<Equipment> getUnbindEquipmentList();

    Equipment getByRoomIdAndId(Long roomId, Long id);

    Result getListForPage(int pno, int psize, String name, Long brandId, Long statusId, String sortField, String sortType, Long roomId);

    Equipment selectByBrandId(long id);

    Equipment selectByStatusId(long id);

    Equipment selectByRoomId(long id);
}
