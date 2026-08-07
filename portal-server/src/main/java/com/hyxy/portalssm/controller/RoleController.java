package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.dto.RoleMenuVO;
import com.hyxy.portalssm.entity.Role;
import com.hyxy.portalssm.service.*;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;
    private final RolePermissionService rolePermissionService;
    private final UserService userService;
    private final MenuRoleService menuRoleService;
    private final MenuService menuService;
    private final PermissionService permissionService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return roleService.getListForPage(pno, psize, sortField, sortType);
    }

    @Operation(summary = "角色详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roleService.selectById(id) == null)
            return Result.fail("角色数据不存在");
        else {
            return Result.ok(roleService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增角色")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody Role entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增时不能指定ID");
        else if (roleService.selectByName(entity.getRoleName()) != null)
            return Result.fail("角色名称已存在");
        else if (entity.getRoleName() == null || entity.getRoleName().isEmpty())
            return Result.fail("角色名称不能为空");
        else {
            roleService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改角色")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody Role entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("修改时必须指定ID");
        else if (roleService.selectById(entity.getId()) == null)
            return Result.fail("角色数据不存在");
        else if (roleService.selectByName(entity.getRoleName()) != null)
            return Result.fail("角色名称已存在");
        else if (entity.getId() == 1)
            return Result.fail("超级管理员角色不允许修改");
        else if (roleService.selectByName(entity.getRoleName()) != null)
            return Result.fail("角色名称已存在");
        else if (entity.getRoleName() == null || entity.getRoleName().isEmpty())
            return Result.fail("角色名称不能为空");
        else {
            roleService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除角色")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roleService.selectById(id) == null)
            return Result.fail("角色数据不存在");
        else if (userService.selectByRoleId(id) != null)
            return Result.fail("该角色已被使用，无法删除");
        else if (id == 1)
            return Result.fail("超级管理员角色不允许删除");
        else {
            roleService.deleteById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "绑定权限")
    @PostMapping("/bind/permission")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result bindPermission(@RequestBody RoleMenuVO roleMenuVO) {
        if (roleMenuVO == null)
            return Result.fail("请求体不能为空");
        else if (roleMenuVO.getId() == null)
            return Result.fail("id不能为空");
        else if (roleMenuVO.getIds() == null)
            return Result.fail("ids不能为空");
        else if (roleMenuVO.getId() == 1)
            return Result.fail("超级管理员角色不允许修改权限");
        else {
            Long userId = roleMenuVO.getId();
            Long[] permissionIds = roleMenuVO.getIds();
            rolePermissionService.bindPermissions(userId, permissionIds);
            return Result.ok("权限绑定成功");
        }
    }

    @Operation(summary = "绑定菜单")
    @PostMapping("/bind/menu")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result bindMenu(@RequestBody RoleMenuVO roleMenuVO) {
        if (roleMenuVO == null)
            return Result.fail("请求体不能为空");
        else if (roleMenuVO.getId() == null)
            return Result.fail("id不能为空");
        else if (roleMenuVO.getIds() == null)
            return Result.fail("ids不能为空");
        else if (roleMenuVO.getId() == 1)
            return Result.fail("超级管理员角色不允许修改菜单权限");
        else {
            Long roleId = roleMenuVO.getId();
            Long[] menuIds = roleMenuVO.getIds();
            menuRoleService.bindMenus(roleId, menuIds);
            HashMap<String, Object> result = new HashMap<>();
            //todo: 子菜单查询
            result.put("menuList", menuRoleService.list());
            result.put("role", roleService.selectById(roleId));
            // result.put("hasMenuList", );
            return Result.ok(result, "菜单绑定成功");
        }
    }

    @Operation(summary = "绑定权限页数据")
    @GetMapping("/bind/permission/data")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result bindPermissionData(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roleService.selectById(id) == null)
            return Result.fail("角色数据不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("role", roleService.selectById(id));
            result.put("permissionList", permissionService.list());
            result.put("permissionIds", rolePermissionService.selectIds(id));
            return Result.ok(result, "查询成功");
        }
    }

    @Operation(summary = "绑定菜单页数据")
    @GetMapping("/bind/menu/data")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result bindMenuData(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roleService.selectById(id) == null)
            return Result.fail("角色数据不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("role", roleService.selectById(id));
            result.put("menuList", menuService.getList());
            result.put("hasMenuList", menuService.selectMenusByRoleId(id));
            return Result.ok(result, "查询成功");
        }
    }
}
