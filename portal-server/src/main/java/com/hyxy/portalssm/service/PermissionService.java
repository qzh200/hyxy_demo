package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Permission;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_permission】的数据库操作Service
 * @createDate 2026-08-04 16:23:53
 */
public interface PermissionService extends IService<Permission> {

    Result getListForPage(int pno, int psize, String sortField, String sortType);

    Permission selectById(Long id);

    void insert(Permission entity);

    void update(Permission entity);

    void deleteById(Long id);
}
