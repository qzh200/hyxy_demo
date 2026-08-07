package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Sex;
import com.hyxy.portalssm.service.SexService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "性别维护")
@RestController
@RequestMapping("/sex")
@RequiredArgsConstructor
public class SexController {

    private final SexService sexService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "sexName", defaultValue = "") String sexName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return sexService.getListForPage(pno, psize, sexName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (sexService.selectById(id) == null)
            return Result.fail("性别不存在");
        else {
            return Result.ok(sexService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody Sex entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增性别不需要传入id");
        else if (sexService.selectByName(entity.getSexName()) != null)
            return Result.fail("性别已存在");
        else {
            sexService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody Sex entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("修改性别需要传入id");
        else if (sexService.selectById(entity.getId()) == null)
            return Result.fail("性别不存在");
        else if (sexService.selectByName(entity.getSexName()) != null)
            return Result.fail("性别已存在");
        else {
            sexService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (sexService.selectById(id) == null)
            return Result.fail("性别不存在");
        else {
            sexService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
