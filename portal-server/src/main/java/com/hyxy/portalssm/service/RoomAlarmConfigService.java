package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RoomAlarmConfig;

/**
 * @author Administrator
 * @description 针对表【t_room_alarm_config(鍛婅?鐩戞祴閰嶇疆)】的数据库操作Service
 * @createDate 2026-08-05 19:31:22
 */
public interface RoomAlarmConfigService extends IService<RoomAlarmConfig> {
    public RoomAlarmConfig getConfig();

    public void saveConfig(RoomAlarmConfig config) ;

    public void start() ;

    public void stop();
}
