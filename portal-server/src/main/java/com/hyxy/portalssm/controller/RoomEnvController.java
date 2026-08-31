package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.RoomEnv;
import com.hyxy.portalssm.service.RoomEnvService;
import com.hyxy.portalssm.service.RoomService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;

@Tag(name = " 机房环境数据")
@RestController
@RequestMapping("/room-env")
@RequiredArgsConstructor
public class RoomEnvController {
    private final RoomEnvService roomEnvService;
    private final RoomService roomService;

    @Operation(summary = " 模拟传感器上报环境数据")
    @PreAuthorize("hasAuthority('permission:insert')")
    @PostMapping("/add")
    public Result add(@RequestBody RoomEnv roomEnv) {
        if (roomEnv == null)
            return Result.fail("请求体不能为空");
        else if (roomEnv.getId() != null)
            return Result.fail("环境数据ID必须为空");
        else {
            roomEnv.setCollectTime(new Date());
            roomEnvService.save(roomEnv);
            return Result.ok("环境数据添加成功");
        }
    }

    @Operation(summary = " 下拉选项（机房列表）")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/options")
    public Result options() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("roomList", roomService.list());
        return Result.ok(result, "机房列表获取成功");
    }

    @Operation(summary = " 分页查询环境数据")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/list/page")
    public Result listForPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "roomId", defaultValue = "-1") Long roomId,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType
    ) {
        return roomEnvService.getListForPage(pno, psize, roomId, sortField, sortType);
    }
}
