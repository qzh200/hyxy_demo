package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxy.portalssm.entity.RolePermission;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_role_permission】的数据库操作Mapper
 * @createDate 2026-08-06 08:43:51
 * @Entity com.hyxy.portalssm.entity.RolePermission
 */
public interface RolePermissionMapper extends BaseMapper<RolePermission> {

    void deleteByUserId(Long userId);

    List<RolePermission> selectByUserId(Long userId);
}




