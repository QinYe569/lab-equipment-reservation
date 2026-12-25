package edu.nxu.lab.controller;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    // 接收图片并落盘，只返回相对路径，数据库存这个值
    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BusinessException(400, "文件为空");
        }
        String original = file.getOriginalFilename();
        String extension = (original != null && original.contains("."))
                ? original.substring(original.lastIndexOf('.'))
                : "";
        // 用 UUID 重命名，避免同名覆盖和文件名里的特殊字符
        String filename = UUID.randomUUID() + extension;

        Path dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
        file.transferTo(dir.resolve(filename).toFile());

        return Result.ok("/uploads/" + filename);
    }
}
