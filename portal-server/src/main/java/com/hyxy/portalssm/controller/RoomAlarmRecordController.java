package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.service.RoomAlarmRecordService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "告警记录查询")
@RestController
@RequestMapping("/room-alarm/record")
@RequiredArgsConstructor
public class RoomAlarmRecordController {
    private final RoomAlarmRecordService roomAlarmRecordService;

    @Operation(summary = "分页查询语音告警记录")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getListForPage(
            @RequestParam(defaultValue = "1") int pno,
            @RequestParam(defaultValue = "10") int psize,
            @RequestParam(defaultValue = "") String roomName,
            @RequestParam(defaultValue = "") String warnParam,
            @RequestParam(defaultValue = "") String phone,
            @RequestParam(defaultValue = "-1") int callStatus,
            @RequestParam(defaultValue = "") String beginTime,
            @RequestParam(defaultValue = "") String endTime,
            @RequestParam(defaultValue = "") String sortField,
            @RequestParam(defaultValue = "") String sortType
    ) {
        return roomAlarmRecordService.selectListForPage(pno, psize, roomName, warnParam, phone, callStatus, beginTime, endTime, sortField, sortType);
    }
}
