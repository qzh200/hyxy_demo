package com.hyxy.portalssm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hyxy.portalssm.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Administrator
 * @description 针对表【t_user】的数据库操作Mapper
 * @createDate 2026-08-04 15:27:58
 * @Entity com.hyxy.portalssm.entity.User
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    User selectJoin(Long id);

    IPage<User> getListForPage(Page<User> page, String username, String sortField, String sortType);
}




