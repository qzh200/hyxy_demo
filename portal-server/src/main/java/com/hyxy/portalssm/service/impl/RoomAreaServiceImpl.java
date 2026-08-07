package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomArea;
import com.hyxy.portalssm.mapper.RoomAreaMapper;
import com.hyxy.portalssm.service.RoomAreaService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoomAreaServiceImpl extends ServiceImpl<RoomAreaMapper, RoomArea> implements RoomAreaService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final RoomAreaMapper roomAreaMapper;

    @Override
    public Result getListForPage(int pno, int psize, String areaName, String sortField, String sortType) {
        Page<RoomArea> page = new Page<>(pno, psize);
        LambdaQueryWrapper<RoomArea> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(areaName)) {
            wrapper.like(RoomArea::getAreaName, areaName);
        }
        applySort(wrapper, sortField, sortType);
        roomAreaMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public RoomArea selectById(Long id) {
        return roomAreaMapper.selectById(id);
    }

    @Override
    public void insert(RoomArea entity) {
        roomAreaMapper.insert(entity);
    }

    @Override
    public void update(RoomArea entity) {
        roomAreaMapper.updateById(entity);
    }

    @Override
    public Result deleteById(Long id) {
        Long roomCount = roomAreaMapper.countRoomByAreaId(id);
        if (roomCount != null && roomCount > 0) {
            return Result.fail("区域存在机房不能删除");
        }
        roomAreaMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    @Override
    public Result selectListAll() {
        HashMap<String, Object> params = new HashMap<>();
        params.put("areaList", roomAreaMapper.selectList(null));
        return Result.ok(params, "查询成功");
    }

    @Override
    public List<RoomArea> getList() {
        return roomAreaMapper.selectList(null);
    }

    @Override
    public RoomArea selectByname(String equals) {
        LambdaQueryWrapper<RoomArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomArea::getAreaName, equals).last("LIMIT 1");
        return roomAreaMapper.selectOne(wrapper);
    }

    private void applySort(LambdaQueryWrapper<RoomArea> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(RoomArea::getId);
            } else {
                wrapper.orderByDesc(RoomArea::getId);
            }
        } else if ("areaName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(RoomArea::getAreaName);
            } else {
                wrapper.orderByDesc(RoomArea::getAreaName);
            }
        } else {
            wrapper.orderByAsc(RoomArea::getId);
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
