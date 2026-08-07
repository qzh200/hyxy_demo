package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Sex;
import com.hyxy.portalssm.mapper.SexMapper;
import com.hyxy.portalssm.service.SexService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SexServiceImpl extends ServiceImpl<SexMapper, Sex> implements SexService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final SexMapper sexMapper;

    @Override
    public Result getListForPage(int pno, int psize, String sexName, String sortField, String sortType) {
        Page<Sex> page = new Page<>(pno, psize);
        LambdaQueryWrapper<Sex> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(sexName)) {
            wrapper.like(Sex::getSexName, sexName);
        }
        applySort(wrapper, sortField, sortType);
        sexMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public Sex selectById(Long id) {
        return sexMapper.selectById(id);
    }

    @Override
    public void insert(Sex entity) {
        sexMapper.insert(entity);
    }

    @Override
    public void update(Sex entity) {
        sexMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        sexMapper.deleteById(id);
    }

    @Override
    public Sex selectByName(String sexName) {
        LambdaQueryWrapper<Sex> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Sex::getSexName, sexName).last("LIMIT 1");
        return sexMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<Sex> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Sex::getId);
            } else {
                wrapper.orderByDesc(Sex::getId);
            }
        } else if ("sexName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(Sex::getSexName);
            } else {
                wrapper.orderByDesc(Sex::getSexName);
            }
        } else {
            wrapper.orderByAsc(Sex::getId);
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
