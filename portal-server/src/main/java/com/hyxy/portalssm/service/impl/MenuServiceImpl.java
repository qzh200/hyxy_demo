package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Menu;
import com.hyxy.portalssm.mapper.MenuMapper;
import com.hyxy.portalssm.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final MenuMapper menuMapper;

    @Override
    public List<Menu> selectMenuListByRoleId(Long roleId) {
        List<Menu> list = menuMapper.selectMenuByRoleId(roleId);
        return buildTree(list);
    }

    @Override
    public List<String> getIconList() {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Menu::getIcon).isNotNull(Menu::getIcon);
        List<Menu> menus = menuMapper.selectList(queryWrapper);
        return menus.stream()
                .map(Menu::getIcon)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Menu selectById(Long id) {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getId, id).last("LIMIT 1");
        return menuMapper.selectOne(queryWrapper);
    }

    @Override
    public List<Menu> selectMenusByRoleId(Long id) {
        return menuMapper.selectMenuByRoleId(id);
    }

    @Override
    public List<Menu> getList() {
        List<Menu> list = menuMapper.selectList(null);
        return buildTree(list);
    }

    @Override
    public Menu selectBychild(long id) {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getPid, id)
                .last("LIMIT 1");
        return menuMapper.selectOne(queryWrapper);
    }

    @Override
    public List<Menu> selectByPid(long id) {
        LambdaQueryWrapper<Menu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getPid, id);
        return menuMapper.selectList(queryWrapper);
    }

    private List<Menu> buildTree(List<Menu> list) {
        List<Menu> baseMenu = list.stream()
                .filter(menu -> Objects.equals(menu.getPid(), -1L))
                .collect(Collectors.toList());
        baseMenu.forEach(menuFather -> list.forEach(menuChild -> {
            if (Objects.equals(menuFather.getId(), menuChild.getPid())) {
                if (menuFather.getChildren() == null) {
                    menuFather.setChildren(new ArrayList<>());
                }
                menuFather.getChildren().add(menuChild);
            }
        }));
        return baseMenu;
    }
}
