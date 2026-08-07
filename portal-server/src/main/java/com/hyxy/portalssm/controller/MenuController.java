package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Menu;
import com.hyxy.portalssm.service.MenuRoleService;
import com.hyxy.portalssm.service.MenuService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {
    private final MenuService menuService;
    private final MenuRoleService menuRoleService;

    @Operation(summary = "修改菜单")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result editMenu(@RequestBody Menu menu) {
        if (menu == null)
            return Result.fail("请求体不能为空");
        else if (menu.getId() == null)
            return Result.fail("菜单id不能为空");
        else if (menuService.selectById(menu.getId()) == null)
            return Result.fail("菜单不存在");
        else if (menuRoleService.selectByMenu(menu.getId()) != null && !menuService.selectById(menu.getId()).getUrl().equals(menu.getUrl()))
            return Result.fail("菜单已被使用，不能修改url");
        else {
            menuService.updateById(menu);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除菜单")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result deleteMenu(@RequestParam long id) {
        if (id < 0)
            return Result.fail("菜单id不能小于0");
        else if (menuService.selectBychild(id) != null)
            return Result.fail("请先删除子菜单");
        else if (menuRoleService.selectByMenu(id) != null)
            return Result.fail("请先删除角色关联");
        else {
            menuService.removeById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "新增主菜单")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result addMenu(@RequestBody Menu menu) {
        if (menu == null)
            return Result.fail("请求体不能为空");
        else if (menu.getId() != null)
            return Result.fail("菜单id必须为空");
        else {
            menuService.save(menu);
            return Result.ok("新增成功");
        }
    }

    @Operation(summary = "新增子菜单")
    @PostMapping("/add/child")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result addSubMenu(@RequestBody Menu menu) {
        if (menu == null)
            return Result.fail("请求体不能为空");
        else if (menu.getId() != null)
            return Result.fail("菜单id必须为空");
        else if (menuService.selectById(menu.getPid()) == null)
            return Result.fail("父菜单不存在");
        else {
            menuService.save(menu);
            return Result.ok("新增成功");
        }
    }

    @Operation(summary = "菜单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getMenu(@PathVariable long id) {
        if (id < 0)
            return Result.fail("菜单id不能小于0");
        else if (menuService.selectById(id) == null)
            return Result.fail("菜单不存在");
        else {
            Menu menu = menuService.getById(id);
            return Result.ok(menu, "查询成功");
        }
    }

    @Operation(summary = "主菜单列表")
    @GetMapping("/list/tree")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getMenuList() {
        List<Menu> menuList = menuService.list();
        return Result.ok(menuList, "查询成功");
    }

    @Operation(summary = "子菜单列表")
    @GetMapping("/list/tree/children")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getSubMenuList(@RequestParam long id) {
        if (id < 0)
            return Result.fail("子菜单id不能小于0");
        else if (menuService.selectById(id) == null)
            return Result.fail("父菜单不存在");
        else {
            List<Menu> menuList = menuService.selectByPid(id);
            return Result.ok(menuList, "查询成功");
        }
    }

    @Operation(summary = "图标列表")
    @GetMapping("/icons")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getIconList() {
        List<String> iconList = menuService.getIconList();
        return Result.ok(iconList, "查询成功");
    }
}
