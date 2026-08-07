package com.hyxy.portalssm.service;

import com.hyxy.portalssm.entity.LogMap;
import com.hyxy.portalssm.util.Result;

public interface LogMapService {

    Result getListForPage(int pno, int psize, String url, String sortField, String sortType);

    LogMap selectById(Long id);

    void insert(LogMap logMap);

    void update(LogMap logMap);

    void deleteById(Long id);
}
