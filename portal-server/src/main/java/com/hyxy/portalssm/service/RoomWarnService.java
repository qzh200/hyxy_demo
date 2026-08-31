package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RoomWarn;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_room_warn】的数据库操作Service
 * @createDate 2026-08-04 21:51:00
 */
public interface RoomWarnService extends IService<RoomWarn> {

    Result getListForPage(int pno, int psize, String sortField, String sortType);

    RoomWarn selectById(Long id);

    void deleteByRoomId(long id);

    RoomWarn getByRoomId(long roomId);
}
