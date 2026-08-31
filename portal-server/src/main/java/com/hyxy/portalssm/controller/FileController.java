package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;

@Tag(name = " 文件上传")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {
    @Value("${app.upload-dir}")
    private String uploadDir;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result upload(@RequestPart("file") MultipartFile file) {
        //todo: 上传文件
        if (file.isEmpty()) {
            return Result.fail("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (originalName.lastIndexOf(".") == -1) {
            return Result.fail("文件格式不正确");
        }
        String hzm = originalName.substring(originalName.lastIndexOf("."));
        String newFileName = UUID.randomUUID() + hzm;
        try {
            File saveFile = new File(uploadDir, newFileName);
            if (!saveFile.getParentFile().exists()) {
                saveFile.getParentFile().mkdirs();
            }
            file.transferTo(saveFile);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("上传失败");
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("name", file.getOriginalFilename());
        map.put("url", "http://localhost:8080/public/" + newFileName);

        return Result.ok(map, "上传成功");
    }

    @Operation(summary = "删除文件")
    @PostMapping("/delete")
    public Result delete(@RequestParam String url) {
        //todo: 删除文件
        int index=url.lastIndexOf("/");
        String fileName=url;
        if(index!=-1)
        {
            fileName=url.substring(index+1);
        }
        File file = new File(uploadDir,fileName);
        if (file.exists()) {
            file.delete();
        }
        return Result.ok(null, "删除成功");
    }
}
