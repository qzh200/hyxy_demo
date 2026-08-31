package com.hyxy.portalssm;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.AssetInfo;
import com.hyxy.portalssm.entity.RoomEnv;
import com.hyxy.portalssm.mapper.AssetInfoMapper;
import com.hyxy.portalssm.mapper.RoomEnvMapper;
import com.hyxy.portalssm.service.AssetInfoService;
import com.hyxy.portalssm.service.AssetUsageService;
import com.hyxy.portalssm.service.DeptService;
import com.hyxy.portalssm.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

@SpringBootTest
@Transactional
public class ApplicationTests {
    @Autowired
    private AssetInfoMapper assetInfoMapper;
    @Autowired
    private AssetUsageService assetUsageService;
    @Autowired
    private AssetInfoService assetInfoService;
    @Autowired
    private DeptService deptService;
    @Autowired
    private RoomService roomService;
    @Autowired
    private RoomEnvMapper roomEnvMapper;

    @Test
    public void test() {
        Page<AssetInfo> page = new Page<>(1, 10);
        IPage<AssetInfo> assetInfoIPage = assetInfoMapper.selectJoin(page, "", "", 1, 2, "asset_name", "asc");
        System.out.println(assetInfoIPage.getRecords());
    }

    @Test
    public void testCount() {
        long id = 1;
        if (assetInfoService.getById(id) == null) {
            System.out.println("该资产信息不存在，无法删除");
        } else if (assetUsageService.countByAssetId(id) > 0) {
            System.out.println("该资产信息已被使用，无法删除");
        }
        assetInfoService.removeById(id);
        System.out.println("删除成功");
    }

    @Test
    public void testDept() {
        System.out.println(deptService.getDeptLevels(14L));
    }

    @Test
    public void testRoom() {
        System.out.println(roomService.selectByRoomAreaId(10L));
    }

    @Test
    public void TestThread() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(2, 5, 60, java.util.concurrent.TimeUnit.SECONDS, new java.util.concurrent.LinkedBlockingQueue<>());
        System.out.println(executor.submit(() -> {
            System.out.println("执行任务");
            return "任务完成";
        }));
    }
    @Test
    public void TestSelectGroupByRoom()
    {
        List<RoomEnv> list=roomEnvMapper.selectGroupByRoom();
        for(RoomEnv roomEnv:list)
        {
            System.out.println(roomEnv);
        }
    }
}
