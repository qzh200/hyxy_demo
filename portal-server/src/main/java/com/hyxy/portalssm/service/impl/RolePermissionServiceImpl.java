package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RolePermission;
import com.hyxy.portalssm.mapper.RolePermissionMapper;
import com.hyxy.portalssm.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Administrator
 * @description 针对表【t_role_permission】的数据库操作Service实现
 * @createDate 2026-08-06 08:43:51
 */
@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl extends ServiceImpl<RolePermissionMapper, RolePermission>
        implements RolePermissionService {
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public void bindPermissions(Long userId, Long[] permissionIds) {
        rolePermissionMapper.deleteByUserId(userId);
        for (Long permissionId : permissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(userId);
            rolePermission.setPermissionId(permissionId);
            rolePermissionMapper.insert(rolePermission);
        }
    }

    @Override
    public List<RolePermission> selectPermissionsByUserId(Long userId) {
        return rolePermissionMapper.selectByUserId(userId);
    }

    @Override
    public List<Long> selectIds(Long id) {
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getRoleId, id);
        return rolePermissionMapper.selectList(queryWrapper).stream().map(RolePermission::getPermissionId).collect(Collectors.toList());
    }

    @Override
    public RolePermission selectByPermissionId(long id) {
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getPermissionId, id)
                .last("LIMIT 1");
        return rolePermissionMapper.selectOne(queryWrapper);
    }
}




