package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.LogMap;
import com.hyxy.portalssm.mapper.LogMapMapper;
import com.hyxy.portalssm.service.LogMapService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class LogMapServiceImpl implements LogMapService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final LogMapMapper logMapMapper;

    @Override
    public Result getListForPage(int pno, int psize, String url, String sortField, String sortType) {
        Page<LogMap> page = new Page<>(pno, psize);
        LambdaQueryWrapper<LogMap> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(url)) {
            wrapper.like(LogMap::getUrl, url);
        }
        applySort(wrapper, sortField, sortType);
        logMapMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public LogMap selectById(Long id) {
        return logMapMapper.selectById(id);
    }

    @Override
    public void insert(LogMap logMap) {
        logMapMapper.insert(logMap);
    }

    @Override
    public void update(LogMap logMap) {
        logMapMapper.updateById(logMap);
    }

    @Override
    public void deleteById(Long id) {
        logMapMapper.deleteById(id);
    }

    private void applySort(LambdaQueryWrapper<LogMap> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(LogMap::getId);
            } else {
                wrapper.orderByDesc(LogMap::getId);
            }
        } else if ("url".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(LogMap::getUrl);
            } else {
                wrapper.orderByDesc(LogMap::getUrl);
            }
        } else {
            wrapper.orderByAsc(LogMap::getId);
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
