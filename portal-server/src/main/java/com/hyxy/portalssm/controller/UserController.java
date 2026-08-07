package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.dto.BindDeptRequest;
import com.hyxy.portalssm.dto.PasswordChangeRequest;
import com.hyxy.portalssm.entity.User;
import com.hyxy.portalssm.service.DeptService;
import com.hyxy.portalssm.service.RolePermissionService;
import com.hyxy.portalssm.service.RoleService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RoleService roleService;
    private final RolePermissionService rolePermissionService;
    private final DeptService deptService;

    @Operation(summary = "修改密码")
    @PostMapping("/password/change")
    public Result changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(request);
        return Result.ok("密码修改成功，请重新登录");
    }

    @Operation(summary = "修改用户")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody User entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("请求体中id不能为空");
        else if (entity.getId() == 1)
            return Result.fail("超级管理员不能修改");
        else if (userService.selectById(entity.getId()) == null)
            return Result.fail("用户不存在");
        else if (userService.selectByName(entity.getUsername()) != null)
            return Result.fail("用户名已存在");
        else if (entity.getUsername() == null || entity.getUsername().isEmpty())
            return Result.fail("用户名不能为空");
        else {
            userService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除用户")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (id == 1)
            return Result.fail("超级管理员不能删除");
        else if (userService.selectById(id) == null)
            return Result.fail("用户不存在");
        else {
            userService.deleteById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "绑定用户部门")
    @PostMapping("/bind/dept")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result bindDept(@RequestBody BindDeptRequest bindDeptRequest) {
        if (bindDeptRequest == null)
            return Result.fail("请求体不能为空");
        else if (userService.selectById(bindDeptRequest.getId()) == null)
            return Result.fail("用户不存在");
        else if (deptService.selectById(bindDeptRequest.getDeptId()) == null)
            return Result.fail("部门不存在");
        else {
            userService.bindDept(bindDeptRequest);
            return Result.ok("部门绑定成功");
        }
    }

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody User entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("请求体中id不能为空");
        else if (entity.getUsername() == null || entity.getUsername().isEmpty())
            return Result.fail("用户名不能为空");
        else if (userService.selectByName(entity.getUsername()) != null)
            return Result.fail("用户名已存在");
        else {
            entity.setInsertTime(new Date());
            userService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (userService.selectById(id) == null)
            return Result.fail("用户不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("roleList", roleService.selectRoleList());
            result.put("user", userService.selectById(id));
            return Result.ok(result, "查询成功");
        }
    }

    @Operation(summary = "新增页角色列表")
    @GetMapping("/role/options")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result roleOptions() {
        return Result.ok(roleService.list(), "查询成功");
    }

    @Operation(summary = "分页查询用户")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "username", defaultValue = "") String username,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return userService.getListForPage(pno, psize, username, sortField, sortType);
    }

    @Operation(summary = "关联部门页数据")
    @GetMapping("/dept/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result userDeptPage(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (userService.selectById(id) == null)
            return Result.fail("用户不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            User dbUser = userService.selectById(id);
            result.put("user", dbUser);
            return Result.ok(result, "查询成功");
        }
    }


}
