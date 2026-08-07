package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RolePermission;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_role_permission】的数据库操作Service
 * @createDate 2026-08-06 08:43:51
 */
public interface RolePermissionService extends IService<RolePermission> {

    void bindPermissions(Long userId, Long[] permissionIds);

    List<RolePermission> selectPermissionsByUserId(Long userId);

    List<Long> selectIds(Long id);

    RolePermission selectByPermissionId(long id);
}
