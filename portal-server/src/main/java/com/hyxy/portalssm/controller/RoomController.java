package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.entity.Equipment;
import com.hyxy.portalssm.entity.Room;
import com.hyxy.portalssm.service.*;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Tag(name = "机房管理")
@RestController
@RequestMapping("/room")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final RoomAreaService roomAreaService;
    private final RoomWarnService roomWarnService;
    private final RoomEnvService roomEnvService;

    @Operation(summary = "解绑机房设备")
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/equipment/delete")
    public Result unbindEquipment(@RequestParam long roomId, @RequestParam long id) {
        Equipment equipment = equipmentService.getByRoomIdAndId(roomId, id);
        if (roomId < 0 || id < 0)
            return Result.fail("id不能小于0");
        else if (equipment == null)
            return Result.fail("设备不存在");
        else if (roomService.selectById(roomId) == null)
            return Result.fail("机房不存在");
        else {
            equipment.setRoomId(null);
            equipmentService.updateById(equipment);
            return Result.ok("解绑成功");
        }
    }

    @Operation(summary = "绑定机房设备")
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/equipment/add")
    public Result bindEquipment(@RequestBody Equipment equipment) {
        if (equipment == null)
            return Result.fail("请求体不能为空");

        else if (roomService.selectById(equipment.getRoomId()) == null)
            return Result.fail("机房不存在");
        else if (equipmentService.getById(equipment.getId()) == null)
            return Result.fail("设备不存在");
        else {
            equipmentService.updateById(equipment);
            return Result.ok("绑定成功");
        }
    }

    @Operation(summary = "修改")
    @PreAuthorize("hasAuthority('permission:update')")
    @PostMapping("/edit")
    public Result edit(@RequestBody Room room) {
        if (room == null)
            return Result.fail("请求体不能为空");
        else if (roomService.selectById(room.getId()) == null)
            return Result.fail("机房不存在");
        else if (roomService.selectByName(room.getName()) != null)
            return Result.fail("机房名称已存在");
        else {
            roomService.updateById(room);
            return Result.ok("修改成功");
        }
    }

    @Operation(summary = "删除")
    @PreAuthorize("hasAuthority('permission:delete')")
    @PostMapping("/delete")
    public Result delete(@RequestParam long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roomService.selectById(id) == null)
            return Result.fail("机房不存在");
        else if (equipmentService.selectByRoomId(id) != null)
            return Result.fail("机房下存在设备，无法删除");
        else {

            roomWarnService.deleteByRoomId(id);
            roomEnvService.deleteByRoomId(id);
            roomService.removeById(id);
            return Result.ok("删除成功");
        }
    }

    @Operation(summary = "新增")
    @PreAuthorize("hasAuthority('permission:insert')")
    @PostMapping("/add")
    public Result add(@RequestBody Room room) {
        if (room == null)
            return Result.fail("请求体不能为空");
        else if (room.getAreaId() < 0)
            return Result.fail("机房区域id不能小于0");
        else if (roomAreaService.selectById(room.getAreaId()) == null)
            return Result.fail("机房区域不存在");
        else if (roomService.selectByName(room.getName()) != null)
            return Result.fail("机房名称已存在");
        else {
            roomService.save(room);
            return Result.ok("新增成功");
        }
    }

    @Operation(summary = "详情")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/{id}")
    public Result detail(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roomService.selectById(id) == null)
            return Result.fail("机房不存在");
        else {
            HashMap<String, Object> data = new HashMap<>();
            data.put("room", roomService.getById(id));
            data.put("areaList", roomAreaService.getList());
            return Result.ok(data, "查询成功");
        }
    }

    @Operation(summary = "下拉选项")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/options")
    public Result options() {
        HashMap<String, Object> data = new HashMap<>();
        data.put("areaList", roomAreaService.getList());
        return Result.ok(data, "查询成功");
    }

    @Operation(summary = "分页查询")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/list/page")
    public Result listPage(
            @RequestParam(value = "pno", defaultValue = "1") int pno,
            @RequestParam(value = "psize", defaultValue = "10") int psize,
            @RequestParam(value = "name", defaultValue = "") String name,
            @RequestParam(value = "areaId", defaultValue = "-1") long areaId,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "sortField", defaultValue = "") String sortField,
            @RequestParam(value = "sortType", defaultValue = "") String sortType) {
        return roomService.getListForPage(pno, psize, name, areaId, phone, sortField, sortType);
    }

    @Operation(summary = "机房未绑定设备列表")
    @PreAuthorize("hasAuthority('permission:query')")
    @GetMapping("/equipment/unbind")
    public Result unbindEquipmentList(
            @RequestParam(value = "roomId", defaultValue = "-1") long roomId) {
        if (roomId < 0) {
            return Result.fail("id不能小于0");
        } else if (roomService.selectById(roomId) == null) {
            return Result.fail("机房不存在");
        } else {
            HashMap<String, Object> params = new HashMap<>();
            params.put("room", roomService.getById(roomId));
            params.put("equipmentList", equipmentService.getUnbindEquipmentList());
            return Result.ok(params, "查询成功");
        }
    }

    @Operation(summary = "关联责任人页数据")
    @PreAuthorize("hasAuthority('permission:update')")
    @GetMapping("/bind/user/{id}")
    public Result bindUserPageData(@PathVariable long id) {
        if (id < 0)
            return Result.fail("id不能小于0");
        else if (roomService.selectById(id) == null)
            return Result.fail("机房不存在");
        else {
            HashMap<String, Object> params = new HashMap<>();
            params.put("room", roomService.getById(id));
            params.put("userList", userService.getList());
            return Result.ok(params, "查询成功");
        }
    }
}