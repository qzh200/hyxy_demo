package com.hyxy.portalssm.config;

import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.service.RoomAlarmConfigService;
import com.hyxy.portalssm.service.RoomAlarmMonitorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoomAlarmStartupRunner implements ApplicationRunner {
    private final RoomAlarmConfigService roomAlarmConfigService;
    private final RoomAlarmMonitorService roomAlarmMonitorService;
    @Override
    public void run(ApplicationArguments args) {
        try {
            RoomAlarmConfig config = roomAlarmConfigService.getConfig();
            if (config != null && config.getEnabled() != null && config.getEnabled() == 1) {
                roomAlarmMonitorService.startMonitor();
                log.info("应用启动：已恢复告警监测程序");
            }
        } catch (Exception e) {
            log.warn("应用启动恢复告警监测失败（请确认已执行 room-alarm.sql）: {}", e.getMessage());
        }
    }
}
