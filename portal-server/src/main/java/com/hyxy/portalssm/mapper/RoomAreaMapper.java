package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxy.portalssm.entity.RoomArea;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoomAreaMapper extends BaseMapper<RoomArea> {

    /**
     * 统计区域下机房数量（机房模块由学生实现，此处直接查表）
     */
    @Select("select count(1) from t_room where area_id = #{areaId}")
    Long countRoomByAreaId(@Param("areaId") Long areaId);
}
