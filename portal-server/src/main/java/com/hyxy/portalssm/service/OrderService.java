package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Order;
import com.hyxy.portalssm.util.Result;

/**
 * @author Administrator
 * @description 针对表【t_order】的数据库操作Service
 * @createDate 2026-08-05 21:19:54
 */
public interface OrderService extends IService<Order> {

    Result getTodoListForPage(int pno, int psize, long orderStatusId, String sortField, String sortType);

    Order selectByStatusId(long id);

    void deleteByEquipmentId(long id);
}
