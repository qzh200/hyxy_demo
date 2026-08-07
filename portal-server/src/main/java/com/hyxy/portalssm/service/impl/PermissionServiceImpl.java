package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Permission;
import com.hyxy.portalssm.mapper.PermissionMapper;
import com.hyxy.portalssm.service.PermissionService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

/**
 * @author Administrator
 * @description 针对表【t_permission】的数据库操作Service实现
 * @createDate 2026-08-04 16:23:53
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission>
        implements PermissionService {
    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");
    private final PermissionMapper permissionMapper;

    @Override
    public Result getListForPage(int pno, int psize, String sortField, String sortType) {
        Page<Permission> page = new Page<>(pno, psize);
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        applySort(wrapper, sortField, sortType);
        permissionMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public Permission selectById(Long id) {
        return permissionMapper.selectById(id);
    }

    @Override
    public void insert(Permission entity) {
        permissionMapper.insert(entity);
    }

    @Override
    public void update(Permission entity) {
        permissionMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        permissionMapper.deleteById(id);
    }

    private void applySort(LambdaQueryWrapper<Permission> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Permission::getId);
            } else {
                wrapper.orderByDesc(Permission::getId);
            }
        } else if ("permissionName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Permission::getPermissionName);
            } else {
                wrapper.orderByDesc(Permission::getPermissionName);
            }
        } else {
            wrapper.orderByAsc(Permission::getId);
        }
    }

    private String normalizeSortType(String sortType) {
        if (!StringUtils.hasText(sortType)) {
            return "asc";
        }
        String lower = sortType.toLowerCase();
        return ALLOWED_SORT.contains(lower) ? lower : "asc";
    }
}




