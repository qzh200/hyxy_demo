package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Order;
import com.hyxy.portalssm.mapper.OrderMapper;
import com.hyxy.portalssm.service.OrderService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_order】的数据库操作Service实现
 * @createDate 2026-08-05 21:19:54
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order>
        implements OrderService {
    private final OrderMapper orderMapper;

    @Override
    public Result getTodoListForPage(int pno, int psize, long orderStatusId, String sortField, String sortType) {
        Page<Order> page = new Page<>(pno, psize);
        IPage<Order> orderPage = orderMapper.getTodoListForPage(page, orderStatusId, sortField, sortType);
        return Result.end(200, orderPage.getRecords(), "待办分页查询成功", orderPage.getTotal());
    }

    @Override
    public Order selectByStatusId(long id) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderStatusId, id)
                .last("LIMIT 1");
        return orderMapper.selectOne(queryWrapper);
    }

    @Override
    public void deleteByEquipmentId(long id) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getEquipmentId, id);
        orderMapper.delete(queryWrapper);
    }
}




