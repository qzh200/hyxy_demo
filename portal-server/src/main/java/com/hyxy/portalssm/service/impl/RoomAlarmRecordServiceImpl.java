package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomAlarmRecord;
import com.hyxy.portalssm.mapper.RoomAlarmRecordMapper;
import com.hyxy.portalssm.service.RoomAlarmRecordService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_record(鏈烘埧鍛婅?璇?煶鎷ㄦ墦璁板綍)】的数据库操作Service实现
 * @createDate 2026-08-05 19:55:18
 */
@Service
@RequiredArgsConstructor
public class RoomAlarmRecordServiceImpl extends ServiceImpl<RoomAlarmRecordMapper, RoomAlarmRecord>
        implements RoomAlarmRecordService {
    private final RoomAlarmRecordMapper roomAlarmRecordMapper;

    @Override
    public Result selectListForPage(int pno, int psize, String roomName, String warnParam, String phone, int callStatus, String beginTime, String endTime, String sortField, String sortType) {
        Page<RoomAlarmRecord> page = new Page<>(pno, psize);
        IPage<RoomAlarmRecord> resultPage = roomAlarmRecordMapper.selectListForPage(page, roomName, warnParam, phone, callStatus, beginTime, endTime, sortField, sortType);
        return new Result(200, resultPage.getRecords(), "查询成功", resultPage.getTotal());
    }
}




