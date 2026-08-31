package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hyxy.portalssm.dto.VoiceCallResult;
import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.entity.RoomAlarmRecord;
import com.hyxy.portalssm.entity.RoomEnv;
import com.hyxy.portalssm.entity.RoomWarn;
import com.hyxy.portalssm.mapper.*;
import com.hyxy.portalssm.service.AliyunVoiceService;
import com.hyxy.portalssm.service.RoomAlarmMonitorService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomAlarmMonitorServiceImpl implements RoomAlarmMonitorService {
    private final RoomAlarmConfigMapper roomAlarmConfigMapper;
    private final RoomEnvMapper roomEnvMapper;
    private final RoomWarnMapper roomWarnMapper;
    private final RoomMapper roomMapper;
    private final RoomAlarmRecordMapper roomAlarmRecordMapper;
    private final AliyunVoiceService aliyunVoiceService;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicReference<Thread> workerRef = new AtomicReference<>();
    private final ConcurrentHashMap<String, AtomicInteger> consecutiveMap = new ConcurrentHashMap<>();
    /**
     * 语音外呼线程池，避免阻塞监测轮询
     */
    private final ExecutorService callExecutor = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "room-alarm-call");
        t.setDaemon(true);
        return t;
    });

    //启动多线程
    @Override
    public synchronized void startMonitor() {
        stopMonitor();
        running.set(true);
        RoomAlarmConfig roomAlarmConfig = roomAlarmConfigMapper.selectOne(new LambdaQueryWrapper<>(RoomAlarmConfig.class).eq(RoomAlarmConfig::getId, 1L));
        Integer initialInterval = roomAlarmConfig.getIntervalSeconds();
        Integer initialNeedCount = roomAlarmConfig.getConsecutiveCount();
        Thread t = new Thread(() -> monitorLoop(initialInterval, initialNeedCount));
        workerRef.set(t);
        t.setDaemon(true);
        t.start();
    }

    //关闭线程
    @Override
    public synchronized void stopMonitor() {
        running.set(false);
        consecutiveMap.clear();
        Thread t = workerRef.getAndSet(null);
        if (t != null)
            t.interrupt();
        try {
            t.join(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    //线程执行的任务封装
    private void monitorLoop(int initialInterval, int initialNeedCount) {
        while (running.get()) {
            List<RoomEnv> roomEnvList = roomEnvMapper.selectGroupByRoom();
            for (RoomEnv roomEnv : roomEnvList) {
                RoomWarn roomWarn = roomWarnMapper.selectOne(new LambdaQueryWrapper<RoomWarn>().eq(RoomWarn::getRoomId, roomEnv.getRoomId()));
                checkMetric(roomEnv.getRoomId(), roomEnv.getRoomName(), roomEnv.getAreaName(), roomEnv.getPhone(),
                        "temperature", roomEnv.getTemperature(), roomWarn.getMaxTemperature(),
                        true, initialNeedCount);
            }
            try {
                Thread.sleep(initialInterval * 1000L);

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    //监测环境数据是否超出了 设置的连续超出次数
    private void checkAllRooms(int needCount) {

    }

    /**
     * 单个环境数据 监测是否超出 设置的连续超出次数
     *
     * @param higherBetter true 表示超过上限告警；false 表示低于下限告警（电压）
     */
    private void checkMetric(Long roomId, String roomName, String areaName, String phone,
                             String paramName, Double current, Integer threshold,
                             boolean higherBetter, int needCount) {
        boolean isWarn = higherBetter ? current > threshold : current < threshold;
        if (isWarn) {
            consecutiveMap.computeIfAbsent(roomId + ":" + paramName, k -> new AtomicInteger(1));
            consecutiveMap.computeIfPresent(roomId + ":" + paramName, (k, v) -> new AtomicInteger(v.incrementAndGet()));
            int count = consecutiveMap.get(roomId + ":" + paramName).get();
            if (count > needCount) {
                consecutiveMap.remove(roomId + ":" + paramName);
                triggerAlarm(roomId, roomName, areaName, phone, paramName, String.valueOf(current), String.valueOf(threshold), higherBetter);
            } else {
                consecutiveMap.computeIfPresent(roomId + ":" + paramName, (k, v) -> new AtomicInteger(0));
            }
        }
    }

    //异步语音外呼 + 写告警记录
    private void triggerAlarm(Long roomId, String roomName, String areaName, String phone,
                              String warnParam, String exceedValue, String thresholdValue,
                              boolean higherBetter) {
        String content = "机房区域为" + areaName + "，设备名称为" + roomName + "，参数" + warnParam + "超过阈值" + thresholdValue + "，当前值为" + exceedValue;
        Future<VoiceCallResult> future = callExecutor.submit(() ->
                aliyunVoiceService.singleCallByTts(phone, content, areaName, roomName, warnParam, exceedValue)
        );
        RoomAlarmRecord roomAlarmRecord = new RoomAlarmRecord();
        roomAlarmRecord.setRoomId(roomId);
        roomAlarmRecord.setRoomName(roomName);
        roomAlarmRecord.setAreaName(areaName);
        roomAlarmRecord.setPhone(phone);
        roomAlarmRecord.setWarnParam(warnParam);
        roomAlarmRecord.setExceedValue(exceedValue);
        roomAlarmRecord.setThresholdValue(thresholdValue);
        try {
            roomAlarmRecord.setCallId(future.get().getCallId());
            roomAlarmRecord.setCallMsg(future.get().getMsg());
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
        roomAlarmRecord.setCallTime(new Date());
        roomAlarmRecordMapper.insert(roomAlarmRecord);
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public void syncFromConfig(RoomAlarmConfig config) {
        if (config != null && config.getEnabled() != null && config.getEnabled() == 1) {
            startMonitor();
        } else {
            stopMonitor();
        }
    }

    @Override
    public Map<String, Object> status() {
        Map<String, Object> map = new HashMap<>(6);
        map.put("running", isRunning());
        //  map.put("config", loadConfig());
        return map;
    }


    @PreDestroy
    public void destroy() {
        stopMonitor();
        callExecutor.shutdownNow();
    }
}
