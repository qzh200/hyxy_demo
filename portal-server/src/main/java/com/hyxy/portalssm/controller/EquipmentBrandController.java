package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.EquipmentBrand;
import com.hyxy.portalssm.service.EquipmentBrandService;
import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "设备品牌管理")
@RestController
@RequestMapping("/equipment-brand")
@RequiredArgsConstructor
public class EquipmentBrandController {

    private final EquipmentBrandService equipmentBrandService;
    private final EquipmentService equipmentService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "brandName", defaultValue = "") String brandName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return equipmentBrandService.getListForPage(pno, psize, brandName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0) {
            return Result.fail("ID不能小于0");
        } else if (equipmentBrandService.selectById(id) == null) {
            return Result.fail("未找到设备品牌");
        } else {
            return Result.ok(equipmentBrandService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody EquipmentBrand entity) {
        if (entity == null)
            return Result.fail("设备品牌信息不能为空");
        else if (entity.getId() != null)
            return Result.fail("ID必须为空");
        else if (equipmentBrandService.selectByName(entity.getBrandName()) != null)
            return Result.fail("设备品牌已存在");
        else {
            equipmentBrandService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody EquipmentBrand entity) {
        if (entity == null)
            return Result.fail("设备品牌信息不能为空");
        else if (entity.getId() == null)
            return Result.fail("ID不能为空");
        else if (equipmentBrandService.selectById(entity.getId()) == null)
            return Result.fail("未找到设备品牌");
        else if (equipmentBrandService.selectByName(entity.getBrandName()) != null)
            return Result.fail("设备品牌已存在");
        else {
            equipmentBrandService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("ID不能小于0");
        else if (equipmentBrandService.selectById(id) == null)
            return Result.fail("未找到设备品牌");
        else if (equipmentService.selectByBrandId(id) != null)
            return Result.fail("该品牌下有设备，不能删除");
        else {
            equipmentBrandService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
