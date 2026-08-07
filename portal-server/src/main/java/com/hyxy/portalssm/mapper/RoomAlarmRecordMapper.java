package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.RoomAlarmRecord;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_record(鏈烘埧鍛婅?璇?煶鎷ㄦ墦璁板綍)】的数据库操作Mapper
 * @createDate 2026-08-05 19:55:18
 * @Entity com.hyxy.portalssm.entity.RoomAlarmRecord
 */
public interface RoomAlarmRecordMapper extends BaseMapper<RoomAlarmRecord> {

    IPage<RoomAlarmRecord> selectListForPage(Page<RoomAlarmRecord> page, String roomName, String warnParam, String phone, int callStatus, String beginTime, String endTime, String sortField, String sortType);
}




