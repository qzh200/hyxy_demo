package com.hyxy.portalssm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hyxy.portalssm.entity.Sex;
import com.hyxy.portalssm.util.Result;

public interface SexService extends IService<Sex> {

    Result getListForPage(int pno, int psize, String sexName, String sortField, String sortType);

    Sex selectById(Long id);

    void insert(Sex entity);

    void update(Sex entity);

    void deleteById(Long id);

    Sex selectByName(String sexName);
}
