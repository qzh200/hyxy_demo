package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.RoomWarn;

/**
 * @author Administrator
 * @description 针对表【t_room_warn】的数据库操作Mapper
 * @createDate 2026-08-04 21:51:00
 * @Entity com.hyxy.portalssm.entity.RoomWarn
 */
public interface RoomWarnMapper extends BaseMapper<RoomWarn> {

    IPage<RoomWarn> selectWithname(Page<RoomWarn> page, String sortField, String sortType);
}




