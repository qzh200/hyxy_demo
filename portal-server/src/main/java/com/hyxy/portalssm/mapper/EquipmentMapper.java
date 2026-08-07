package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.Equipment;

/**
 * @author Administrator
 * @description 针对表【t_equipment】的数据库操作Mapper
 * @createDate 2026-08-04 19:05:16
 * @Entity com.hyxy.portalssm.entity.Equipment
 */
public interface EquipmentMapper extends BaseMapper<Equipment> {

    IPage<Equipment> selectListForPage(Page<Equipment> page, String name, Long brandId, Long statusId, String sortField, String sortType, Long roomId);
}




