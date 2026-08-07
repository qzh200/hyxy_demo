package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Equipment;
import com.hyxy.portalssm.mapper.EquipmentMapper;
import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_equipment】的数据库操作Service实现
 * @createDate 2026-08-04 19:05:16
 */
@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment>
        implements EquipmentService {
    private final EquipmentMapper equipmentMapper;

    @Override
    public List<Equipment> getUnbindEquipmentList() {
        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.isNull(Equipment::getRoomId);
        return equipmentMapper.selectList(queryWrapper);
    }

    @Override
    public Equipment getByRoomIdAndId(Long roomId, Long id) {
        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Equipment::getRoomId, roomId);
        queryWrapper.eq(Equipment::getId, id)
                .last("LIMIT 1");
        return equipmentMapper.selectOne(queryWrapper);
    }

    @Override
    public Result getListForPage(int pno, int psize, String name, Long brandId, Long statusId, String sortField, String sortType, Long roomId) {
        Page<Equipment> page = new Page<>(pno, psize);
        IPage<Equipment> resultPage = equipmentMapper.selectListForPage(page, name, brandId, statusId, sortField, sortType, roomId);
        return new Result(200, resultPage.getRecords(), "查询成功", resultPage.getTotal());
    }

    @Override
    public Equipment selectByBrandId(long id) {
        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Equipment::getBrandId, id)
                .last("LIMIT 1");
        return equipmentMapper.selectOne(queryWrapper);
    }

    @Override
    public Equipment selectByStatusId(long id) {
        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Equipment::getStatusId, id)
                .last("LIMIT 1");
        return equipmentMapper.selectOne(queryWrapper);
    }

    @Override
    public Equipment selectByRoomId(long id) {
        LambdaQueryWrapper<Equipment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Equipment::getRoomId, id)
                .last("LIMIT 1");
        return equipmentMapper.selectOne(queryWrapper);
    }
}




