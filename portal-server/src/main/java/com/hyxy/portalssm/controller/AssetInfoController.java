package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.AssetInfo;
import com.hyxy.portalssm.service.*;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = "资产信息管理")
@RestController
@RequestMapping("/asset-info")
@RequiredArgsConstructor
public class AssetInfoController {
    private final AssetInfoService assetInfoService;
    private final AssetTypeService assetTypeService;
    private final AssetStatusService assetStatusService;
    private final DeptService assetDeptService;
    private final AssetUsageService assetUsageService;
    private final DeptService deptService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "assetName", defaultValue = "") String assetName,
            @RequestParam(value = "assetNo", defaultValue = "") String assetNo,
            @RequestParam(value = "assetTypeId", defaultValue = "-1") long assetTypeId,
            @RequestParam(value = "assetStatusId", defaultValue = "-1") long assetStatusId,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return assetInfoService.getListForPage(pno, psize, assetName, assetNo, assetTypeId, assetStatusId, sortField, sortType);
    }

    @Operation(summary = "下拉选项")
    @GetMapping("/options")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listOptions() {
        HashMap<String, Object> options = new HashMap<>();
        options.put("typeList", assetTypeService.list());
        options.put("statusList", assetStatusService.list());
        options.put("deptList", assetDeptService.list());
        return Result.ok(options, "查询成功");
    }

    @Operation(summary = "全部资产（下拉）")
    @GetMapping("/list/all")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listAll() {
        return Result.ok(assetInfoService.list(), "查询成功");
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody AssetInfo entity) {
        if (entity == null)
            return Result.fail("资产信息不能为空");
        else if (entity.getId() == null || entity.getId() < 0)
            return Result.fail("资产id不能为空");
        else if (entity.getAssetNo() == null)
            return Result.fail("资产编号不能为空");
        else if (assetInfoService.getById(entity.getId()) == null)
            return Result.fail("资产信息不存在");
        else {
            assetInfoService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (assetInfoService.getById(id) == null)
            return Result.fail("资产信息不存在");
        else if (assetUsageService.getByAssetId(id) != null)
            return Result.fail("资产已被使用，无法删除");
        else {
            assetInfoService.removeById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody AssetInfo entity) {
        if (entity == null)
            return Result.fail("资产信息不能为空");
        else if (entity.getId() != null)
            return Result.fail("资产id必须为空");
        else if (entity.getAssetNo() == null)
            return Result.fail("资产编号不能为空");
        else {
            assetInfoService.save(entity);
            return Result.ok("新增成功");
        }
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getById(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (assetInfoService.getById(id) == null)
            return Result.fail("资产信息不存在");
        else {
            HashMap<String, Object> data = new HashMap<>();
            data.put("info", assetInfoService.getById(id));
            data.put("typeList", assetTypeService.list());
            data.put("statusList", assetStatusService.list());
            data.put("deptLevels", deptService.getDeptLevels(assetInfoService.getById(id).getDeptId()));
            return Result.ok(data, "查询成功");
        }
    }
}
