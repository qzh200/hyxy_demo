package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.AssetStatus;
import com.hyxy.portalssm.service.AssetInfoService;
import com.hyxy.portalssm.service.AssetStatusService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资产状态维护")
@RestController
@RequestMapping("/assets-status")
@RequiredArgsConstructor
public class AssetStatusController {

    private final AssetStatusService assetStatusService;
    private final AssetInfoService assetInfoService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "assetStatusName", defaultValue = "") String assetStatusName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return assetStatusService.getListForPage(pno, psize, assetStatusName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (assetStatusService.selectById(id) == null)
            return Result.fail("资产状态不存在");
        else {
            return Result.ok(assetStatusService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody AssetStatus entity) {
        if (entity == null)
            return Result.fail("资产状态不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增时资产状态ID应为空");
        else if (assetStatusService.selectByName(entity.getAssetStatusName()) != null)
            return Result.fail("资产状态已存在");
        assetStatusService.insert(entity);
        return Result.ok("添加成功");
    }


    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody AssetStatus entity) {
        if (entity == null)
            return Result.fail("资产状态不能为空");
        else if (entity.getId() == null || entity.getId() < 0)
            return Result.fail("资产状态ID不能为空");
        else if (assetStatusService.selectById(entity.getId()) == null)
            return Result.fail("资产状态不存在");
        else if (assetStatusService.selectByName(entity.getAssetStatusName()) != null)
            return Result.fail("资产状态已存在");
        else {
            assetStatusService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (assetStatusService.selectById(id) == null)
            return Result.fail("资产状态不存在");
        else if (assetInfoService.countByStatusId(id) > 0)
            return Result.fail("该状态下有资产信息，无法删除");
        else {
            assetStatusService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
