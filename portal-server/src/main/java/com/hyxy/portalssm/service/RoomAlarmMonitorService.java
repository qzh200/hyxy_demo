package com.hyxy.portalssm.service;

import com.hyxy.portalssm.entity.RoomAlarmConfig;

import java.util.Map;

public interface RoomAlarmMonitorService {
    //启动多线程

    public void startMonitor();
    //关闭线程

    public void stopMonitor();


    public boolean isRunning();


    public void syncFromConfig(RoomAlarmConfig config);


    public Map<String, Object> status();

}
