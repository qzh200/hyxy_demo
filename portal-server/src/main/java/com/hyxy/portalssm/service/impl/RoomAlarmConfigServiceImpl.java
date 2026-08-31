package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.mapper.RoomAlarmConfigMapper;
import com.hyxy.portalssm.service.RoomAlarmConfigService;
import com.hyxy.portalssm.service.RoomAlarmMonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_config(鍛婅?鐩戞祴閰嶇疆)】的数据库操作Service实现
 * @createDate 2026-08-05 19:31:22
 */
@Service
@RequiredArgsConstructor
public class RoomAlarmConfigServiceImpl extends ServiceImpl<RoomAlarmConfigMapper, RoomAlarmConfig>
        implements RoomAlarmConfigService {
    private final RoomAlarmConfigMapper roomAlarmConfigMapper;
    private final RoomAlarmMonitorService roomAlarmMonitorService;

    //获取告警启动设置参数
    @Override
    public RoomAlarmConfig getConfig() {
        List<RoomAlarmConfig> roomAlarmConfigList = roomAlarmConfigMapper.selectList(null);
        if (roomAlarmConfigList != null && !roomAlarmConfigList.isEmpty()) {
            return roomAlarmConfigList.get(0);
        } else {
            RoomAlarmConfig roomAlarmConfig = new RoomAlarmConfig();
            roomAlarmConfig.setId(1L);
            roomAlarmConfig.setEnabled(0);
            roomAlarmConfig.setIntervalSeconds(30);
            roomAlarmConfig.setUpdateTime(new Date());
            roomAlarmConfig.setConsecutiveCount(3);
            return roomAlarmConfig;
        }
    }

    //保存告警启动设置参数
    @Override
    public void saveConfig(RoomAlarmConfig config) {

    }

    //启动监测
    @Override
    public void start() {
        RoomAlarmConfig roomAlarmConfig=getConfig();
        roomAlarmConfig.setEnabled(1);
        roomAlarmConfigMapper.updateById(roomAlarmConfig);
        roomAlarmMonitorService.startMonitor();
    }

    //关闭监测
    @Override
    public void stop() {

    }
}




