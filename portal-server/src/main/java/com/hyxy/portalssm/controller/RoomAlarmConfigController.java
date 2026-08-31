package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.RoomAlarmConfig;
import com.hyxy.portalssm.service.RoomAlarmConfigService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
        roomAlarmConfigService.stop();
        HashMap<String, Object> response = new HashMap<>();
        response.put("running", false);
        response.put("config", roomAlarmConfigService.getConfig());
        return Result.ok(response, "关闭成功");
    }

    @Operation(summary = "启动自动监测")
    @PostMapping("/start")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result startAlarm() {
        roomAlarmConfigService.start();
        HashMap<String, Object> response = new HashMap<>();
        response.put("running", true);
        response.put("config", roomAlarmConfigService.getConfig());
        return Result.ok(response, "启动成功");
    }

    @Operation(summary = "查询监测配置与运行状态")
    @GetMapping("/config")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getAlarmConfig() {
        HashMap<String, Object> response = new HashMap<>();
        response.put("running", roomAlarmConfigService.getConfig().getEnabled() == 1);
        response.put("config", roomAlarmConfigService.getConfig());
        return Result.ok(response, "查询成功");
    }

    @Operation(summary = "保存监测参数")
    @PostMapping("/config")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result saveAlarmConfig(@RequestBody RoomAlarmConfig roomAlarmConfig) {
        if (roomAlarmConfig == null) {
            return Result.fail("请求体不能为空");
        } else {
            HashMap<String, Object> response = new HashMap<>();
            response.put("running", roomAlarmConfigService.getConfig().getEnabled() == 1);
            response.put("config", roomAlarmConfigService.getConfig());
            roomAlarmConfigService.saveConfig(roomAlarmConfig);
            return Result.ok(response, "保存成功");
        }
    }
}
