package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Permission;
import com.hyxy.portalssm.service.PermissionService;
import com.hyxy.portalssm.service.RolePermissionService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "权限管理")
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
public class PermissionController {
    private final PermissionService permissionService;
    private final RolePermissionService rolePermissionService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return permissionService.getListForPage(pno, psize, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (permissionService.selectById(id) == null)
            return Result.fail("权限数据不存在");
        else {
            return Result.ok(permissionService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody Permission entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增时不能指定ID");
        else {
            permissionService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody Permission entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("修改时必须指定ID");
        else if (permissionService.selectById(entity.getId()) == null)
            return Result.fail("权限数据不存在");
        else if (rolePermissionService.selectByPermissionId(entity.getId()) != null
                && !permissionService.selectById(entity.getId()).getPermissionKey().equals(entity.getPermissionKey()))
            return Result.fail("该权限已被角色使用，权限代码无法修改");
        else {
            permissionService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (permissionService.selectById(id) == null)
            return Result.fail("权限数据不存在");
        else if (rolePermissionService.selectByPermissionId(id) != null)
            return Result.fail("该权限已被角色使用，无法删除");
        else {
            permissionService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
