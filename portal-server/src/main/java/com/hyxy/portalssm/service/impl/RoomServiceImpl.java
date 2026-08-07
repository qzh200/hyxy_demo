package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.Room;
import com.hyxy.portalssm.mapper.RoomMapper;
import com.hyxy.portalssm.mapper.UserMapper;
import com.hyxy.portalssm.service.RoomService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @author Administrator
 * @description 针对表【t_room】的数据库操作Service实现
 * @createDate 2026-08-04 19:01:36
 */
@Service
@RequiredArgsConstructor
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room>
        implements RoomService {
    private static final Set<String> ALLOWED_SORT = Set.of("asc", "desc");
    private final RoomMapper roomMapper;
    private final UserMapper userMapper;

    @Override
    public Result getListForPage(int pno, int psize, String name, Long areaId, String phone, String sortField, String sortType) {
        Page<Room> page = new Page<>(pno, psize);
        List<Room> rooms = roomMapper.selectListForPage(page, name, areaId, phone, sortField, sortType);
        return new Result(200, rooms, "查询成功", page.getTotal());
    }

    @Override
    public List<Room> selectByRoomAreaId(Long id) {
        LambdaQueryWrapper<Room> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Room::getAreaId, id);
        return roomMapper.selectList(queryWrapper);
    }

    @Override
    public Room selectById(long roomId) {
        return roomMapper.selectById(roomId);
    }

    @Override
    public Room selectByName(String name) {
        LambdaQueryWrapper<Room> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Room::getName, name)
                .last("LIMIT 1");
        return roomMapper.selectOne(queryWrapper);
    }

}




