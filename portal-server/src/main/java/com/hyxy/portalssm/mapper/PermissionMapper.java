package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxy.portalssm.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_permission】的数据库操作Mapper
 * @createDate 2026-08-04 16:23:53
 * @Entity com.hyxy.portalssm.entity.Permission
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    List<Permission> selectPermissionListByRoleId(@Param("roleId") Long roleId);
}




