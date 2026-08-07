package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.AssetUsage;
import com.hyxy.portalssm.service.AssetInfoService;
import com.hyxy.portalssm.service.AssetUsageService;
import com.hyxy.portalssm.service.DeptService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@Tag(name = "资产使用管理")
@RestController
@RequestMapping("/asset-usage")
@RequiredArgsConstructor
public class AssetUsageController {
    private final AssetUsageService assetUsageService;
    private final AssetInfoService assetInfoService;
    private final UserService userService;
    private final DeptService deptService;

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody AssetUsage assetUsage) {
        if (assetUsage == null)
            return Result.fail("资产使用状态信息不能为空");
        else if (assetUsage.getId() == null || assetUsage.getId() < 0)
            return Result.fail("id不能小于0");
        else if (assetUsageService.getById(assetUsage.getId()) == null)
            return Result.fail("资产使用状态信息不存在");
        else {
            assetUsageService.update(assetUsage);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("参数错误");
        else if (assetUsageService.getById(id) == null)
            return Result.fail("资产使用状态信息不存在");
        else {
            assetUsageService.removeById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody AssetUsage assetUsage) {
        if (assetUsage == null)
            return Result.fail("资产使用状态信息不能为空");
        else if (assetUsage.getId() != null)
            return Result.fail("资产使用状态信息ID必须为空");
        else {
            assetUsageService.save(assetUsage);
            return Result.ok("新增成功");
        }
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (assetUsageService.getById(id) == null)
            return Result.fail("资产使用状态信息不存在");
        else {
            HashMap<String, Object> data = new HashMap<>();
            data.put("deptList", deptService.list());
            data.put("userList", userService.list());
            data.put("assetList", assetInfoService.list());
            data.put("usage", assetUsageService.selectById(id));
            return Result.ok(data, "查询成功");
        }
    }

    @Operation(summary = "下拉选项")
    @GetMapping("/options")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result options() {
        HashMap<String, List<?>> options = new HashMap<>();
        options.put("assetList", assetInfoService.list());
        options.put("userList", userService.list());
        return Result.ok(options, "查询成功");
    }

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(@RequestParam(value = "pno", defaultValue = "1") Integer pno,
                           @RequestParam(value = "psize", defaultValue = "10") Integer psize,
                           @RequestParam(value = "assetName", defaultValue = "") String assetName,
                           @RequestParam(value = "userName", defaultValue = "") String userName,
                           @RequestParam(value = "assetId", defaultValue = "-1") long assetId,
                           @RequestParam(value = "sortField", defaultValue = "sortField") String sortField,
                           @RequestParam(value = "sortType", defaultValue = "sortType") String sortType) {
        return assetUsageService.listPage(pno, psize, assetName, userName, assetId, sortField, sortType);
    }
}
