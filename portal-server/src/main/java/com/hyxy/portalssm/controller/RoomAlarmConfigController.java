package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.service.RoomAlarmConfigService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;

@Tag(name = "告警启动设置")
@RestController
@RequestMapping("/room-alarm")
@RequiredArgsConstructor
public class RoomAlarmConfigController {
    private final RoomAlarmConfigService roomAlarmConfigService;

    @Operation(summary = "关闭自动监测")
    @PostMapping("/stop")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result stopAlarm() {
        RoomAlarmConfig roomAlarmConfig = roomAlarmConfigService.getOne(null);
        roomAlarmConfig.setEnabled(0);
        roomAlarmConfig.setUpdateTime(new Date());
        roomAlarmConfigService.updateById(roomAlarmConfig);
        HashMap<String, Object> map = new HashMap<>();
        map.put("running", false);
        map.put("config", roomAlarmConfig);
        return Result.ok(map, "关闭成功");
    }

    @Operation(summary = "启动自动监测")
    @PostMapping("/start")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result startAlarm() {
        RoomAlarmConfig roomAlarmConfig = roomAlarmConfigService.getOne(null);
        roomAlarmConfig.setEnabled(1);
        roomAlarmConfig.setUpdateTime(new Date());
        roomAlarmConfigService.updateById(roomAlarmConfig);
        HashMap<String, Object> map = new HashMap<>();
        map.put("running", true);
        map.put("config", roomAlarmConfig);
        return Result.ok(map, "启动成功");
    }

    @Operation(summary = "查询监测配置与运行状态")
    @GetMapping("/config")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getAlarmConfig() {
        RoomAlarmConfig roomAlarmConfig = roomAlarmConfigService.getOne(null);
        HashMap<String, Object> map = new HashMap<>();
        map.put("running", roomAlarmConfig.getEnabled() == 1);
        map.put("config", roomAlarmConfig);
        return Result.ok(map, "查询成功");
    }

    @Operation(summary = "保存监测参数")
    @PostMapping("/config")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result saveAlarmConfig(@RequestBody RoomAlarmConfig roomAlarmConfig) {
        if (roomAlarmConfig == null) {
            return Result.fail("请求体不能为空");
        } else {
            roomAlarmConfig.setUpdateTime(new Date());
            roomAlarmConfig.setId(1L);
            roomAlarmConfigService.updateById(roomAlarmConfig);
            HashMap<String, Object> map = new HashMap<>();
            map.put("running", roomAlarmConfig.getEnabled() == 1);
            map.put("config", roomAlarmConfig);
            return Result.ok(map, "保存成功");
        }
    }
}
