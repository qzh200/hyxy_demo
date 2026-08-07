package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Equipment;
import com.hyxy.portalssm.service.EquipmentBrandService;
import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.service.EquipmentStatusService;
import com.hyxy.portalssm.service.OrderService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = "设备管理")
@RestController
@RequestMapping("/equipment")
@RequiredArgsConstructor
public class EquipmentController {
    private final EquipmentService equipmentService;
    private final EquipmentStatusService equipmentStatusService;
    private final EquipmentBrandService equipmentBrandService;
    private final OrderService orderService;

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody Equipment equipment) {
        if (equipment == null)
            return Result.fail("设备信息不能为空");
        else if (equipment.getId() == null)
            return Result.fail("设备信息ID必须为空");
        else if (equipmentService.getById(equipment.getId()) == null)
            return Result.fail("未找到设备");
        else {
            equipmentService.updateById(equipment);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (equipmentService.getById(id) == null)
            return Result.fail("未找到设备");
        else {
            orderService.deleteByEquipmentId(id);
            equipmentService.removeById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody Equipment equipment) {
        if (equipment == null)
            return Result.fail("设备信息不能为空");
        else if (equipment.getId() != null)
            return Result.fail("设备信息ID必须为空");
        else {
            equipmentService.save(equipment);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (equipmentService.getById(id) == null)
            return Result.fail("未找到设备");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("statusList", equipmentStatusService.selectListAll());
            result.put("equipment", equipmentService.getById(id));
            result.put("brandList", equipmentBrandService.selectListAll());
            return Result.ok(result, "查询成功");
        }
    }

    @Operation(summary = "下拉选项")
    @GetMapping("/options")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result options() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("statusList", equipmentStatusService.selectListAll());
        result.put("brandList", equipmentBrandService.selectListAll());
        return Result.ok(result, "查询成功");
    }

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result list(@RequestParam(defaultValue = "1") int pno,
                       @RequestParam(defaultValue = "10") int psize,
                       @RequestParam(defaultValue = "") String name,
                       @RequestParam(defaultValue = "-1") Long brandId,
                       @RequestParam(defaultValue = "-1") Long statusId,
                       @RequestParam(defaultValue = "") String sortField,
                       @RequestParam(defaultValue = "desc") String sortType,
                       @RequestParam(defaultValue = "-1") Long roomId) {
        return equipmentService.getListForPage(pno, psize, name, brandId, statusId, sortField, sortType, roomId);
    }
}
