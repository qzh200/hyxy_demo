package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.Room;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_room】的数据库操作Mapper
 * @createDate 2026-08-04 19:01:36
 * @Entity com.hyxy.portalssm.entity.Room
 */
public interface RoomMapper extends BaseMapper<Room> {

    List<Room> selectListForPage(Page<Room> page, String name, Long areaId, String phone, String sortField, String sortType);
}




