package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Dept;
import com.hyxy.portalssm.service.DeptService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "部门维护")
@RestController
@RequestMapping("/dept")
@RequiredArgsConstructor
public class DeptController {

    private final DeptService deptService;
    private final UserService userService;

    @Operation(summary = "分页查询部门")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "pid", defaultValue = "-1") Long pid,
            @RequestParam(value = "name", defaultValue = "") String name,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return deptService.getListForPage(pno, psize, pid, name, sortField, sortType);
    }

    @Operation(summary = "部门图标列表")
    @GetMapping("/icons")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result icons() {
        return Result.ok(deptService.iconList(), "查询成功");
    }

    @Operation(summary = "按父级查询部门")
    @GetMapping("/list/pid")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listByPid(@RequestParam long pid) {
        if (deptService.getDeptListByPid(pid) == null)
            return Result.fail("未找到父级部门");
        else
            return deptService.getDeptListByPid(pid);
    }

    @Operation(summary = "部门详情")
    @GetMapping("/{id:\\d+}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("部门ID不能小于0");
        else if (deptService.selectById(id) == null)
            return Result.fail("未找到部门");
        else
            return Result.ok(deptService.selectById(id), "查询成功");
    }

    @Operation(summary = "新增部门")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody Dept dept) {
        if (dept == null)
            return Result.fail("部门信息不能为空");
        else if (dept.getId() != null)
            return Result.fail("部门ID必须为空");
        else if (deptService.selectByName(dept.getName()) != null)
            return Result.fail("部门名称已存在");
        else {
            deptService.insert(dept);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改部门")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody Dept dept) {
        if (dept == null)
            return Result.fail("部门信息不能为空");
        else if (dept.getId() == null)
            return Result.fail("部门ID不能为空");
        else if (deptService.getById(dept.getId()) == null)
            return Result.fail("未找到部门");
        else {
            deptService.update(dept);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除部门")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("部门ID不能小于0");
        else if (deptService.getById(id) == null)
            return Result.fail("未找到部门");
        else if (deptService.getDeptListByPid(id) != null)
            return Result.fail("该部门下有子部门，不能删除");
        else if (userService.getByDeptId(id) != null)
            return Result.fail("该部门下有用户，不能删除");
        else {
            deptService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
