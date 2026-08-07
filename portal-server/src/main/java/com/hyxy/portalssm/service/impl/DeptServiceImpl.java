package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Dept;
import com.hyxy.portalssm.mapper.DeptMapper;
import com.hyxy.portalssm.service.DeptService;
import com.hyxy.portalssm.util.MenuIcons;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author Administrator
 * @description 针对表【t_dept】的数据库操作Service实现
 * @createDate 2026-08-04 21:17:19
 */
@Service
@RequiredArgsConstructor
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept>
        implements DeptService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final DeptMapper deptMapper;

    @Override
    public Result getListForPage(int pno, int psize, Long pid, String name, String sortField, String sortType) {
        Page<Dept> page = new Page<>(pno, psize);
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getPid, pid);
        if (StringUtils.hasText(name)) {
            wrapper.like(Dept::getName, name);
        }
        applySort(wrapper, sortField, sortType);
        deptMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public Dept selectById(Long id) {
        return deptMapper.selectById(id);
    }

    @Override
    public void insert(Dept dept) {
        deptMapper.insert(dept);
    }

    @Override
    public void update(Dept dept) {
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        List<Dept> all = deptMapper.selectList(null);
        List<Long> idList = new ArrayList<>();
        collectDeleteIds(id, idList, all);
        if (!idList.isEmpty()) {
            deptMapper.deleteBatchIds(idList);
        }
    }

    @Override
    public Result getDeptListByPid(Long pid) {
        List<Dept> list = deptMapper.selectList(new LambdaQueryWrapper<Dept>().eq(Dept::getPid, pid));
        return Result.end(200, list, "查询成功", list.size());
    }

    @Override
    public List<String> iconList() {
        return MenuIcons.list();
    }

    @Override
    public List<Dept> selectListAll() {
        return deptMapper.selectList(new LambdaQueryWrapper<Dept>().orderByAsc(Dept::getId));
    }

    @Override
    public List<HashMap<String, Object>> getDeptLevels(Long deptId) {
        List<HashMap<String, Object>> allDepts = getDeptLevelsRecursive(deptId, new ArrayList<>());
        Collections.reverse(allDepts);
        return allDepts;
    }

    @Override
    public Dept selectByName(String name) {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getName, name).last("LIMIT 1");
        return deptMapper.selectOne(wrapper);
    }

    private List<HashMap<String, Object>> getDeptLevelsRecursive(Long deptId, List<HashMap<String, Object>> allDepts) {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        Dept dept = deptMapper.selectOne(wrapper.eq(Dept::getId, deptId));
        if (deptId == null || dept == null) {
            return allDepts;
        }
        LambdaQueryWrapper<Dept> wrapper1 = new LambdaQueryWrapper<>();
        List<Dept> depts = deptMapper.selectList(wrapper1.eq(Dept::getPid, dept.getPid()));
        HashMap<String, Object> deptMap = new HashMap<>();
        deptMap.put("selectedId", deptId);
        deptMap.put("options", depts);
        allDepts.add(deptMap);
        return getDeptLevelsRecursive(dept.getPid(), allDepts);
    }

    private void collectDeleteIds(Long id, List<Long> idList, List<Dept> all) {
        if (idList.isEmpty()) {
            idList.add(id);
        }
        for (Dept dept : all) {
            if (Objects.equals(dept.getPid(), id)) {
                idList.add(dept.getId());
                if (Objects.equals(dept.getIsLeaf(), 0)) {
                    collectDeleteIds(dept.getId(), idList, all);
                }
            }
        }
    }

    private void applySort(LambdaQueryWrapper<Dept> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Dept::getId);
            } else {
                wrapper.orderByDesc(Dept::getId);
            }
        } else if ("name".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Dept::getName);
            } else {
                wrapper.orderByDesc(Dept::getName);
            }
        } else {
            wrapper.orderByAsc(Dept::getId);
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




