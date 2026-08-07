package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.MenuRole;

/**
 * @author Administrator
 * @description 针对表【t_menu_role】的数据库操作Service
 * @createDate 2026-08-06 10:57:26
 */
public interface MenuRoleService extends IService<MenuRole> {

    void bindMenus(Long roleId, Long[] menuIds);

    MenuRole selectByMenu(long id);
}
