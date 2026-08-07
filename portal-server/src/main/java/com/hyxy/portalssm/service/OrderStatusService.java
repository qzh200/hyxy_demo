package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.OrderStatus;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface OrderStatusService extends IService<OrderStatus> {

    Result getListForPage(int pno, int psize, String statusName, String sortField, String sortType);

    OrderStatus selectById(Long id);

    void insert(OrderStatus entity);

    void update(OrderStatus entity);

    void deleteById(Long id);

    List<OrderStatus> selectListAll();

    OrderStatus selectByName(String statusName);
}
