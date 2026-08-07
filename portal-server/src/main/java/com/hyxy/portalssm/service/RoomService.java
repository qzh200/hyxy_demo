package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Room;
import com.hyxy.portalssm.util.Result;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_room】的数据库操作Service
 * @createDate 2026-08-04 19:01:36
 */
public interface RoomService extends IService<Room> {

    Result getListForPage(int pno, int psize, String name, Long areaId, String phone, String sortField, String sortType);

    List<Room> selectByRoomAreaId(Long id);

    Room selectById(long roomId);

    Room selectByName(String name);

}
