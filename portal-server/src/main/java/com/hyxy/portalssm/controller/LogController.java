package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.service.LogService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "日志管理")
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @Operation(summary = "分页查询日志")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "url", defaultValue = "") String url,
            @RequestParam(value = "username", defaultValue = "") String username,
            @RequestParam(value = "action", defaultValue = "") String action,
            @RequestParam(value = "beginTime", defaultValue = "") String beginTime,
            @RequestParam(value = "endTime", defaultValue = "") String endTime,
            @RequestParam(value = "sortField", defaultValue = "time") String sortField,
            @RequestParam(value = "sortType", defaultValue = "desc") String sortType) {
        return logService.getListForPage(pno, psize, url, username, action, beginTime, endTime, sortField, sortType);
    }
}
