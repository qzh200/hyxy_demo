package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.Order;

/**
 * @author Administrator
 * @description 针对表【t_order】的数据库操作Mapper
 * @createDate 2026-08-05 21:19:54
 * @Entity com.hyxy.portalssm.entity.Order
 */
public interface OrderMapper extends BaseMapper<Order> {

    IPage<Order> getTodoListForPage(Page<Order> page, long orderStatusId, String sortField, String sortType);
}




