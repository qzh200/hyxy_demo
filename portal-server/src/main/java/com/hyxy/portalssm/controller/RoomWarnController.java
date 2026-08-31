package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.RoomWarn;
import com.hyxy.portalssm.service.RoomService;
import com.hyxy.portalssm.service.RoomWarnService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = " 机房告警管理")
@RestController
@RequestMapping("/room-warn")
@RequiredArgsConstructor
public class RoomWarnController {
    private final RoomWarnService roomWarnService;
    private final RoomService roomService;

    @Operation(summary = " 保存告警配置")
    @PreAuthorize("hasAuthority('permission:insert')")
    @PostMapping("/edit")
    public Result edit(@RequestBody RoomWarn roomWarn) {
        if (roomWarn == null)
            return Result.fail("请求体不能为空");
        else if (roomWarnService.getById(roomWarn.getId()) == null)
            return Result.fail("告警配置不存在");
        else {
            roomWarnService.updateById(roomWarn);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = " 分页查询")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/list/page")
    public Result listPage(@RequestParam(value = "pno", defaultValue = "1") int pno,
                           @RequestParam(value = "psize", defaultValue = "10") int psize,
                           @RequestParam(value = "sortField", defaultValue = "") String sortField,
                           @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return roomWarnService.getListForPage(pno, psize, sortField, sortType);
    }

    @Operation(summary = "告警配置详情")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/edit/{roomId}")
    public Result getRoomWarn(@PathVariable long roomId) {
        if (roomId < 0)
            return Result.fail("id不能小于0");
        else if (roomWarnService.getByRoomId(roomId) == null)
            return Result.fail("机房告警配置不存在");
        else {
            HashMap<String, Object> roomWarn = new HashMap<>();
            roomWarn.put("roomWarn", roomWarnService.getByRoomId(roomId));
            roomWarn.put("room", roomService.getById(roomId));
            return Result.ok(roomWarn, "查询成功");
        }
    }
}