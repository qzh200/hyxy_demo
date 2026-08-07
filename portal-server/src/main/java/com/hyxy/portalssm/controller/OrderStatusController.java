package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.OrderStatus;
import com.hyxy.portalssm.service.OrderService;
import com.hyxy.portalssm.service.OrderStatusService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工单状态管理")
@RestController
@RequestMapping("/order-status")
@RequiredArgsConstructor
public class OrderStatusController {

    private final OrderStatusService orderStatusService;
    private final OrderService orderService;

    @Operation(summary = "分页查询")
    @GetMapping("/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "statusName", defaultValue = "") String statusName,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return orderStatusService.getListForPage(pno, psize, statusName, sortField, sortType);
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (orderStatusService.selectById(id) == null)
            return Result.fail("工单状态不存在");

        else {
            return Result.ok(orderStatusService.selectById(id), "查询成功");
        }
    }

    @Operation(summary = "新增")
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result add(@RequestBody OrderStatus entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() != null)
            return Result.fail("新增时不能指定ID");
        else if (orderStatusService.selectByName(entity.getStatusName()) != null)
            return Result.fail("工单状态已存在");
        else {
            orderStatusService.insert(entity);
            return Result.ok("添加成功");
        }
    }

    @Operation(summary = "修改")
    @PostMapping("/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result edit(@RequestBody OrderStatus entity) {
        if (entity == null)
            return Result.fail("请求体不能为空");
        else if (entity.getId() == null)
            return Result.fail("修改时必须指定ID");
        else if (orderStatusService.selectById(entity.getId()) == null)
            return Result.fail("工单状态不存在");
        else if (orderStatusService.selectByName(entity.getStatusName()) != null)
            return Result.fail("工单状态已存在");
        else {
            orderStatusService.update(entity);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (orderStatusService.selectById(id) == null)
            return Result.fail("工单状态不存在");
        else if (orderService.selectByStatusId(id) != null)
            return Result.fail("该工单状态已被使用，无法删除");
        else {
            orderStatusService.deleteById(id);
            return Result.ok("删除成功");
        }
    }
}
