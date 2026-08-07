package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.service.EquipmentService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.UUID;

@Tag(name = " 文件上传")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {
    private static final Path UPLOAD_DIR = Paths.get("D:\\华育兴业\\开发版\\portal-server\\public");
    private EquipmentService equipmentService;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result upload(@RequestPart("file") MultipartFile file) {
        //todo: 上传文件
        if (file.isEmpty()) {
            return Result.fail("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String safeName = originalName == null
                ? UUID.randomUUID().toString()
                : Paths.get(originalName).getFileName().toString();
        try {
            Files.createDirectories(UPLOAD_DIR);
            Path target = UPLOAD_DIR.resolve(safeName).normalize();
            if (!target.startsWith(UPLOAD_DIR)) {
                return Result.fail("文件名不合法");
            }
            file.transferTo(target);
        } catch (IOException e) {
            return Result.fail(e.getMessage());
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("name", file.getOriginalFilename());
        map.put("url", "http://localhost:8080/public/" + file.getOriginalFilename());

        return Result.ok(map, "上传成功");
    }

    @Operation(summary = "删除文件")
    @PostMapping("/delete")
    public Result delete(@RequestParam String url) {
        //todo: 删除文件
        File file = new File(url);
        if (file.exists()) {
            file.delete();
        }
        return Result.ok(null, "删除成功");
    }
}
