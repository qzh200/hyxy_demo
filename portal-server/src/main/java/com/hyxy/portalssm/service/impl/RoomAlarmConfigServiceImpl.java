package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.mapper.RoomAlarmConfigMapper;
import com.hyxy.portalssm.service.RoomAlarmConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_config(鍛婅?鐩戞祴閰嶇疆)】的数据库操作Service实现
 * @createDate 2026-08-05 19:31:22
 */
@Service
@RequiredArgsConstructor
public class RoomAlarmConfigServiceImpl extends ServiceImpl<RoomAlarmConfigMapper, RoomAlarmConfig>
        implements RoomAlarmConfigService {
}




