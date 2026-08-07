package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.LogMap;
import com.hyxy.portalssm.service.LogMapService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "日志行为维护")
@RestController
@RequestMapping("/log-map")
@RequiredArgsConstructor
public class LogMapController {

    private final LogMapService logMapService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "url", defaultValue = "") String url,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return logMapService.getListForPage(pno, psize, url, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("日志行为id不能小于0");
        else if (logMapService.selectById(id) == null)
            return Result.fail("日志行为不存在");
        else {
            return Result.ok(logMapService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody LogMap logMap) {
        if (logMap == null)
            return Result.fail("日志行为不能为空");
        else if (logMap.getId() != null)
            return Result.fail("日志行为id必须为空");
        else {
            logMapService.insert(logMap);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody LogMap logMap) {
        if (logMap == null)
            return Result.fail("日志行为不能为空");
        else if (logMap.getId() == null)
            return Result.fail("日志行为id不能为空");
        else if (logMapService.selectById(logMap.getId()) == null)
            return Result.fail("日志行为不存在");
        else if (!logMapService.selectById(logMap.getId()).getUrl().equals(logMap.getUrl()))
            return Result.fail("日志行为url不可修改");
        else {
            logMapService.update(logMap);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("日志行为id不能小于0");
        else if (logMapService.selectById(id) == null)
            return Result.fail("日志行为不存在");
        else {
            logMapService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
