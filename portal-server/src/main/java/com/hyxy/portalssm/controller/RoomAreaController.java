package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.RoomArea;
import com.hyxy.portalssm.service.RoomAreaService;
import com.hyxy.portalssm.service.RoomService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "机房区域维护")
@RestController
@RequestMapping("/room-area")
@RequiredArgsConstructor
public class RoomAreaController {

    private final RoomAreaService roomAreaService;
    private final RoomService roomService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "areaName", defaultValue = "") String areaName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return roomAreaService.getListForPage(pno, psize, areaName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roomAreaService.selectById(id) == null)
            return Result.fail("机房区域不存在");
        else {
            return Result.ok(roomAreaService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody RoomArea entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增时id必须为空");
        else if (roomAreaService.selectByname(entity.getAreaName()).getAreaName().equals(entity.getAreaName()))
            return Result.fail("机房区域名称已存在");
        else {
            roomAreaService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody RoomArea entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("修改时id不能为空");
        else if (roomAreaService.selectById(entity.getId()) == null)
            return Result.fail("机房区域不存在");
        else if (roomAreaService.selectByname(entity.getAreaName()) != null && !roomAreaService.selectByname(entity.getAreaName()).getId().equals(entity.getId()))
            return Result.fail("机房区域名称已存在");

        else {
            roomAreaService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roomAreaService.selectById(id) == null)
            return Result.fail("机房区域不存在");
        else if (!roomService.selectByRoomAreaId(id).isEmpty()) {
            return Result.fail("该区域下有机房，不能删除");
        } else {
            return roomAreaService.deleteById(id);
        }
    }
}
