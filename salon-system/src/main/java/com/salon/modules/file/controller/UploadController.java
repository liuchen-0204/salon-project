package com.salon.modules.file.controller;

import com.salon.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final long MAX_SIZE = 5 * 1024 * 1024L; // 5MB

    @Operation(summary = "上传图片")
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("图片大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只能上传图片文件");
        }

        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".")
                ? original.substring(original.lastIndexOf('.'))
                : ".jpg";
        String filename = LocalDate.now() + "-" + UUID.randomUUID().toString().replace("-", "") + ext;

        File dir = new File(System.getProperty("java.io.tmpdir"), "salon-uploads");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("无法创建上传目录：" + dir.getAbsolutePath());
        }
        File dest = new File(dir, filename);
        file.transferTo(dest);

        Map<String, String> data = new HashMap<>();
        data.put("url", "/uploads/" + filename);
        return Result.success(data);
    }
}
