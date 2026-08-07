package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Order;
import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.service.OrderService;
import com.hyxy.portalssm.service.OrderStatusService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = "工单管理")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final OrderStatusService orderStatusService;

    @Operation(summary = "待办处理（修改处理状态）")
    @PostMapping("/todo/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result editTodo(@RequestBody Order order) {
        if (order == null)
            return Result.fail("请求体不能为空");
        else if (order.getId() == null)
            return Result.fail("待办处理id为空");
        else if (order.getOrderStatusId() == null)
            return Result.fail("待办处理orderStatusId为空");
        else {
            orderService.updateById(order);
            return Result.ok("待办处理成功");
        }
    }

    @Operation(summary = "故障上报修改")
    @PostMapping("/problem/edit")
    @PreAuthorize("hasAuthority('permission:update')")
    public Result editProblem(@RequestBody Order order) {
        if (order == null)
            return Result.fail("请求体不能为空");
        else if (order.getId() == null)
            return Result.fail("故障上报id为空");
        else if (order.getOrderStatusId() == null)
            return Result.fail("故障上报orderStatusId为空");
        else {
            orderService.updateById(order);
            return Result.ok("故障上报修改成功");
        }
    }

    @Operation(summary = "故障上报删除")
    @PostMapping("/problem/delete")
    @PreAuthorize("hasAuthority('permission:delete')")
    public Result deleteProblem(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (orderService.getById(id) == null)
            return Result.fail("故障上报不存在");
        else {
            orderService.removeById(id);
            return Result.ok("故障上报删除成功");
        }
    }

    @Operation(summary = "故障上报新增")
    @PostMapping("/problem/add")
    @PreAuthorize("hasAuthority('permission:insert')")
    public Result createProblem(@RequestBody Order order) {
        if (order == null)
            return Result.fail("请求体不能为空");
        else if (order.getId() != null)
            return Result.fail("故障上报id不为空");
        else {
            orderService.save(order);
            return Result.ok("故障上报新增成功");
        }
    }

    @Operation(summary = "待办详情（仅处理人为当前用户）")
    @GetMapping("/todo/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getTodo(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (orderService.getById(id) == null)
            return Result.fail("待办详情不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("order", orderService.getById(id));
            result.put("equipmentList", equipmentService.list());
            result.put("userList", userService.list());
            result.put("orderStatusList", orderStatusService.list());
            return Result.ok(result, "待办详情获取成功");
        }
    }

    @Operation(summary = "待办分页查询（仅处理人为当前用户）")
    @GetMapping("/todo/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getTodoListForPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "orderStatusId", defaultValue = "-1") Long orderStatusId,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType
    ) {
        return orderService.getTodoListForPage(pno, psize, orderStatusId, sortField, sortType);
    }

    @Operation(summary = "工单详情")
    @GetMapping("/problem/{id}")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getProblem(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (orderService.getById(id) == null)
            return Result.fail("工单详情不存在");
        else {
            HashMap<String, Object> result = new HashMap<>();
            result.put("order", orderService.getById(id));
            result.put("equipmentList", equipmentService.list());
            result.put("userList", userService.list());
            return Result.ok(result, "工单详情获取成功");
        }
    }

    @Operation(summary = "表单下拉选项")
    @GetMapping("/problem/options")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getProblemOptions() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("equipmentList", equipmentService.list());
        result.put("userList", userService.list());
        result.put("orderStatusList", orderStatusService.list());
        return Result.ok(result, "表单下拉选项获取成功");
    }

    @Operation(summary = "故障-待办分页查询")
    @GetMapping("/problem/list/page")
    @PreAuthorize("hasAuthority('permission:query')")
    public Result getProblemListForPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "orderStatusId", defaultValue = "-1") long orderStatusId,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType
    ) {
        return orderService.getTodoListForPage(pno, psize, orderStatusId, sortField, sortType);
    }

}
