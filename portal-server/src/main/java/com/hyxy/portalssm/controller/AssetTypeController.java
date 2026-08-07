package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.AssetType;
import com.hyxy.portalssm.service.AssetInfoService;
import com.hyxy.portalssm.service.AssetTypeService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资产类型维护")
@RestController
@RequestMapping("/assets")
@RequiredArgsConstructor
public class AssetTypeController {
    private final AssetTypeService assetTypeService;
    private final AssetInfoService assetInfoService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAnyAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "assetTypeName", defaultValue = "") String assetTypeName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return assetTypeService.getListForPage(pno, psize, assetTypeName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('permission:query')")
    public Result detail(@PathVariable Long id) {
        if (id < 0) {
            return Result.fail("id不能小于0");
        } else if (assetTypeService.selectById(id) == null) {
            return Result.fail("资产类型不存在");
        } else {
            return Result.ok(assetTypeService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('permission:insert')")
    public Result add(@RequestBody AssetType assetType) {
        if (assetType == null)
            return Result.fail("资产类型不能为空");
        else if (assetType.getId() != null)
            return Result.fail("资产类型ID必须为空");
        else if (assetTypeService.selectByName(assetType.getAssetTypeName()) != null)
            return Result.fail("资产类型名称已存在");
        else {
            assetTypeService.insert(assetType);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody AssetType assetType) {
        if (assetType == null)
            return Result.fail("资产类型不能为空");
        else if (assetType.getId() == null || assetType.getId() < 0)
            return Result.fail("资产类型ID不能为空");
        else if (assetTypeService.selectById(assetType.getId()) == null)
            return Result.fail("资产类型不存在");
        else if (assetTypeService.selectByName(assetType.getAssetTypeName()) != null)
            return Result.fail("资产类型名称已存在");
        else {
            assetTypeService.update(assetType);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam Long id) {
        if (id < 0) {
            return Result.fail("id不能小于0");
        } else if (assetTypeService.selectById(id) == null) {
            return Result.fail("资产类型不存在");
        } else if (assetInfoService.countByTypeId(id) > 0) {
            return Result.fail("该资产类型已被使用，无法删除");
        } else {
            assetTypeService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
