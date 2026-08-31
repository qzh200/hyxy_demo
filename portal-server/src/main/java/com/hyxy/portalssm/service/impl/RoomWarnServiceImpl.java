package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomWarn;
import com.hyxy.portalssm.mapper.RoomWarnMapper;
import com.hyxy.portalssm.service.RoomWarnService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author Administrator
 * @description 针对表【t_room_warn】的数据库操作Service实现
 * @createDate 2026-08-04 21:51:00
 */
@Service
@RequiredArgsConstructor
public class RoomWarnServiceImpl extends ServiceImpl<RoomWarnMapper, RoomWarn>
        implements RoomWarnService {
    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");
    private final RoomWarnMapper roomWarnMapper;

    @Override
    public Result getListForPage(int pno, int psize, String sortField, String sortType) {
        Page<RoomWarn> page = new Page<>(pno, psize);
        IPage<RoomWarn> resultPage = roomWarnMapper.selectWithname(page, sortField, sortType);
        return Result.end(200, resultPage.getRecords(), "查询成功", resultPage.getTotal());
    }

    @Override
    public RoomWarn selectById(Long id) {
        LambdaQueryWrapper<RoomWarn> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoomWarn::getId, id)
                .last("LIMIT 1");
        return roomWarnMapper.selectOne(queryWrapper);
    }

    @Override
    public void deleteByRoomId(long id) {
        LambdaQueryWrapper<RoomWarn> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoomWarn::getRoomId, id);
        roomWarnMapper.delete(queryWrapper);
    }

    @Override
    public RoomWarn getByRoomId(long roomId) {
        LambdaQueryWrapper<RoomWarn> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoomWarn::getRoomId, roomId)
                .last("LIMIT 1");
        return roomWarnMapper.selectOne(queryWrapper);
    }

}




