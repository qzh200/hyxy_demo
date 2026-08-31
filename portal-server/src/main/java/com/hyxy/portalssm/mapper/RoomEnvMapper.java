package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.RoomEnv;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_room_env(鏈烘埧鐜??鏁版嵁)】的数据库操作Mapper
 * @createDate 2026-08-05 20:44:53
 * @Entity com.hyxy.portalssm.entity.RoomEnv
 */
public interface RoomEnvMapper extends BaseMapper<RoomEnv> {

    IPage<RoomEnv> selectListForPage(Page<RoomEnv> page, Long roomId, String sortField, String sortType);
    List<RoomEnv> selectGroupByRoom();
}




