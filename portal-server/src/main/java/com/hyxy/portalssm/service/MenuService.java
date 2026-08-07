package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {

    /**
     * 按角色查询菜单树（登录/当前用户信息）
     */
    List<Menu> selectMenuListByRoleId(Long roleId);

    List<String> getIconList();

    Menu selectById(Long id);

    List<Menu> selectMenusByRoleId(Long id);

    List<Menu> getList();

    Menu selectBychild(long id);

    List<Menu> selectByPid(long id);
}
