package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hyxy.portalssm.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【t_menu】的数据库操作Mapper
 * @createDate 2026-08-04 16:20:32
 * @Entity com.hyxy.portalssm.entity.Menu
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
    List<Menu> selectMenuByRoleId(@Param("roleId") Long roleId);
}




