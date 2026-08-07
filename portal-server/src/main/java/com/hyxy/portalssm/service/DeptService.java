package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Dept;
import com.hyxy.portalssm.util.Result;

import java.util.HashMap;
import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_dept】的数据库操作Service
 * @createDate 2026-08-04 21:17:19
 */
public interface DeptService extends IService<Dept> {

    Result getListForPage(int pno, int psize, Long pid, String name, String sortField, String sortType);

    Dept selectById(Long id);

    void insert(Dept dept);

    void update(Dept dept);

    void deleteById(Long id);

    Result getDeptListByPid(Long pid);

    List<String> iconList();

    List<Dept> selectListAll();

    List<HashMap<String, Object>> getDeptLevels(Long deptId);

    Dept selectByName(String name);
}
