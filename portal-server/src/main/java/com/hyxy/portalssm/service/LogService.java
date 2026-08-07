package com.hyxy.portalssm.service;

import com.hyxy.portalssm.entity.Log;
import com.hyxy.portalssm.util.Result;

public interface LogService {

    void insertLog(Log log);

    Result getListForPage(int pno, int psize, String url, String username, String action,
                          String beginTime, String endTime, String sortField, String sortType);
}
