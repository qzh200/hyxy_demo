package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RoomAlarmRecord;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_record(鏈烘埧鍛婅?璇?煶鎷ㄦ墦璁板綍)】的数据库操作Service
 * @createDate 2026-08-05 19:55:18
 */
public interface RoomAlarmRecordService extends IService<RoomAlarmRecord> {

    Result selectListForPage(int pno, int psize, String roomName, String warnParam, String phone, int callStatus, String beginTime, String endTime, String sortField, String sortType);
}
