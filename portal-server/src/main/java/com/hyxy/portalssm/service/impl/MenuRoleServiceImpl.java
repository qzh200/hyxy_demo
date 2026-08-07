package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.MenuRole;
import com.hyxy.portalssm.mapper.MenuRoleMapper;
import com.hyxy.portalssm.service.MenuRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_menu_role】的数据库操作Service实现
 * @createDate 2026-08-06 10:57:26
 */
@Service
@RequiredArgsConstructor
public class MenuRoleServiceImpl extends ServiceImpl<MenuRoleMapper, MenuRole>
        implements MenuRoleService {
    private final MenuRoleMapper menuRoleMapper;

    @Override
    public void bindMenus(Long roleId, Long[] menuIds) {
        LambdaQueryWrapper<MenuRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MenuRole::getRoleId, roleId);
        menuRoleMapper.delete(queryWrapper);
        for (Long menuId : menuIds) {
            MenuRole menuRole = new MenuRole();
            menuRole.setRoleId(roleId);
            menuRole.setMenuId(menuId);
            menuRoleMapper.insert(menuRole);
        }
    }

    @Override
    public MenuRole selectByMenu(long id) {
        LambdaQueryWrapper<MenuRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MenuRole::getMenuId, id)
                .last("LIMIT 1");
        return menuRoleMapper.selectOne(queryWrapper);
    }
}




