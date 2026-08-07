package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Role;
import com.hyxy.portalssm.mapper.RoleMapper;
import com.hyxy.portalssm.service.RoleService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_role】的数据库操作Service实现
 * @createDate 2026-08-04 16:10:43
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role>
        implements RoleService {

    private final RoleMapper roleMapper;

    @Override
    public Result getListForPage(int pno, int psize, String sortField, String sortType) {
        Page<Role> page = new Page<>(pno, psize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (!sortField.isEmpty() && !sortType.isEmpty()) {
            if (sortType.equalsIgnoreCase("asc")) {
                wrapper.orderByAsc(Role::getId);
            } else if (sortType.equalsIgnoreCase("desc")) {
                wrapper.orderByDesc(Role::getId);
            } else {
                wrapper.orderByAsc(Role::getId);
            }
        }
        IPage<Role> result = roleMapper.selectPage(page, wrapper);
        return Result.end(200, result.getRecords(), "查询成功", result.getTotal());
    }

    @Override
    public Role selectById(Long id) {
        return roleMapper.selectById(id);
    }

    @Override
    public void insert(Role entity) {
        roleMapper.insert(entity);
    }

    @Override
    public void update(Role entity) {
        roleMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    public List<Role> selectRoleList() {
        return roleMapper.selectList(new LambdaQueryWrapper<>());
    }

    @Override
    public Role selectByName(String roleName) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleName, roleName)
                .last("LIMIT 1");
        return roleMapper.selectOne(wrapper);
    }
}




