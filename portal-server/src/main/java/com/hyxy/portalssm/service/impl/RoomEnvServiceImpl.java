package com.hyxy.portalssm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hyxy.portalssm.entity.RoomEnv;
import com.hyxy.portalssm.mapper.RoomEnvMapper;
import com.hyxy.portalssm.service.RoomEnvService;
import com.hyxy.portalssm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Administrator
 * @description 针对表【t_room_env(鏈烘埧鐜??鏁版嵁)】的数据库操作Service实现
 * @createDate 2026-08-05 20:44:53
 */
@Service
@RequiredArgsConstructor
public class RoomEnvServiceImpl extends ServiceImpl<RoomEnvMapper, RoomEnv>
        implements RoomEnvService {
    private final RoomEnvMapper roomEnvMapper;

    @Override
    public Result getListForPage(int pno, int psize, Long roomId, String sortField, String sortType) {
        Page<RoomEnv> page = new Page<>(pno, psize);
        IPage<RoomEnv> iPage = roomEnvMapper.selectListForPage(page, roomId, sortField, sortType);
        return Result.end(200, iPage.getRecords(), "环境数据分页查询成功", iPage.getTotal());
    }

    @Override
    public void deleteByRoomId(long id) {
        LambdaQueryWrapper<RoomEnv> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RoomEnv::getRoomId, id);
        roomEnvMapper.delete(queryWrapper);
    }
}




