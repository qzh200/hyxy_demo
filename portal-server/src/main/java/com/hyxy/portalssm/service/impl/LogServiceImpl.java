package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.Log;
import com.hyxy.portalssm.mapper.LogMapper;
import com.hyxy.portalssm.service.LogService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final LogMapper logMapper;

    @Override
    public void insertLog(Log log) {
        logMapper.insert(log);
    }

    @Override
    public Result getListForPage(int pno, int psize, String url, String username, String action,
                                 String beginTime, String endTime, String sortField, String sortType) {
        Page<Log> page = new Page<>(pno, psize);
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(url)) {
            wrapper.like(Log::getUrl, url.trim());
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(Log::getUsername, username.trim());
        }
        if (StringUtils.hasText(action)) {
            wrapper.like(Log::getAction, action.trim());
        }
        if (StringUtils.hasText(beginTime)) {
            LocalDateTime begin = LocalDate.parse(beginTime.trim()).atStartOfDay();
            wrapper.ge(Log::getTime, Date.from(begin.atZone(ZoneId.of("GMT+8")).toInstant()));
        }
        if (StringUtils.hasText(endTime)) {
            LocalDateTime end = LocalDate.parse(endTime.trim()).atTime(LocalTime.of(23, 59, 59));
            wrapper.le(Log::getTime, Date.from(end.atZone(ZoneId.of("GMT+8")).toInstant()));
        }
        String safeType = normalizeSortType(sortType);
        if ("time".equals(sortField)) {
            wrapper.orderBy(true, "asc".equals(safeType), Log::getTime);
        } else if ("id".equals(sortField)) {
            wrapper.orderBy(true, "asc".equals(safeType), Log::getId);
        } else {
            wrapper.orderByDesc(Log::getTime);
        }
        logMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    private String normalizeSortType(String sortType) {
        if (!StringUtils.hasText(sortType)) {
            return "desc";
        }
        String lower = sortType.trim().toLowerCase();
        return ALLOWED_SORT.contains(lower) ? lower : "desc";
    }
}
