package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.EquipmentStatus;
import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.service.EquipmentStatusService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "设备状态管理")
@RestController
@RequestMapping("/equipment-status")
@RequiredArgsConstructor
public class EquipmentStatusController {

    private final EquipmentStatusService equipmentStatusService;
    private final EquipmentService equipmentService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "statusName", defaultValue = "") String statusName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return equipmentStatusService.getListForPage(pno, psize, statusName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("设备状态id不能小于0");
        else if (equipmentStatusService.selectById(id) == null)
            return Result.fail("未找到设备状态");
        else {
            return Result.ok(equipmentStatusService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody EquipmentStatus entity) {
        if (entity == null)
            return Result.fail("设备状态信息不能为空");
        else if (entity.getId() != null)
            return Result.fail("设备状态id必须为空");
        else if (equipmentStatusService.selectByName(entity.getStatusName()) != null)
            return Result.fail("设备状态名称已存在");
        else {
            equipmentStatusService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody EquipmentStatus entity) {
        if (entity == null)
            return Result.fail("设备状态信息不能为空");
        else if (entity.getId() == null)
            return Result.fail("设备状态id不能为空");
        else if (equipmentStatusService.selectById(entity.getId()) == null)
            return Result.fail("未找到设备状态");
        else if (equipmentStatusService.selectByName(entity.getStatusName()) != null)
            return Result.fail("设备状态名称已存在");
        else {
            equipmentStatusService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("设备状态id不能小于0");
        else if (equipmentStatusService.selectById(id) == null)
            return Result.fail("未找到设备状态");
        else if (equipmentService.selectByStatusId(id) != null)
            return Result.fail("该设备状态正在使用，无法删除");
        else {
            equipmentStatusService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
