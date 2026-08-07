package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.RoomArea;
import com.hyxy.portalssm.util.Result;

import java.util.List;

public interface RoomAreaService extends IService<RoomArea> {

    Result getListForPage(int pno, int psize, String areaName, String sortField, String sortType);

    RoomArea selectById(Long id);

    void insert(RoomArea entity);

    void update(RoomArea entity);

    Result deleteById(Long id);

    Result selectListAll();

    List<RoomArea> getList();

    RoomArea selectByname(String equals);
}
