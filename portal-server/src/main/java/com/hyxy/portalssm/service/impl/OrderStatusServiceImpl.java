package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.OrderStatus;
import com.hyxy.portalssm.mapper.OrderStatusMapper;
import com.hyxy.portalssm.service.OrderStatusService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderStatusServiceImpl extends ServiceImpl<OrderStatusMapper, OrderStatus> implements OrderStatusService {

    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");

    private final OrderStatusMapper orderStatusMapper;

    @Override
    public List<OrderStatus> selectListAll() {
        return orderStatusMapper.selectList(
                new LambdaQueryWrapper<OrderStatus>().orderByAsc(OrderStatus::getId));
    }

    @Override
    public OrderStatus selectByName(String statusName) {
        LambdaQueryWrapper<OrderStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderStatus::getStatusName, statusName)
                .last("LIMIT 1");
        return orderStatusMapper.selectOne(wrapper);
    }

    @Override
    public Result getListForPage(int pno, int psize, String statusName, String sortField, String sortType) {
        Page<OrderStatus> page = new Page<>(pno, psize);
        LambdaQueryWrapper<OrderStatus> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(statusName)) {
            wrapper.like(OrderStatus::getStatusName, statusName);
        }
        applySort(wrapper, sortField, sortType);
        orderStatusMapper.selectPage(page, wrapper);
        return Result.end(200, page.getRecords(), "查询成功", page.getTotal());
    }

    @Override
    public OrderStatus selectById(Long id) {
        return orderStatusMapper.selectById(id);
    }

    @Override
    public void insert(OrderStatus entity) {
        orderStatusMapper.insert(entity);
    }

    @Override
    public void update(OrderStatus entity) {
        orderStatusMapper.updateById(entity);
    }

    @Override
    public void deleteById(Long id) {
        orderStatusMapper.deleteById(id);
    }

    private void applySort(LambdaQueryWrapper<OrderStatus> wrapper, String sortField, String sortType) {
        String safeType = normalizeSortType(sortType);
        if ("id".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(OrderStatus::getId);
            } else {
                wrapper.orderByDesc(OrderStatus::getId);
            }
        } else if ("statusName".equals(sortField)) {
            if ("asc".equals(safeType)) {
                wrapper.orderByAsc(OrderStatus::getStatusName);
            } else {
                wrapper.orderByDesc(OrderStatus::getStatusName);
            }
        } else {
            wrapper.orderByAsc(OrderStatus::getId);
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
