package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Role;
import com.hyxy.portalssm.util.Result;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_role】的数据库操作Service
 * @createDate 2026-08-04 16:10:43
 */
public interface RoleService extends IService<Role> {

    Result getListForPage(int pno, int psize, String sortField, String sortType);

    Role selectById(Long id);

    void insert(Role entity);

    void update(Role entity);

    void deleteById(Long id);

    List<Role> selectRoleList();

    Role selectByName(String roleName);
}
