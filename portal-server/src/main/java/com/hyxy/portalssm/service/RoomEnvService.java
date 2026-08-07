package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RoomEnv;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_room_env(鏈烘埧鐜??鏁版嵁)】的数据库操作Service
 * @createDate 2026-08-05 20:44:53
 */
public interface RoomEnvService extends IService<RoomEnv> {
    Result getListForPage(int pno, int psize, Long roomId, String sortField, String sortType);

    void deleteByRoomId(long id);
}
