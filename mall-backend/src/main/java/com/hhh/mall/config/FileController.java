package com.hhh.mall.controller;

import com.hhh.mall.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/file")
@CrossOrigin
public class FileController {

    // 图片保存在项目根目录下的 uploads 文件夹中
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        try {
            // 1. 确保目录存在，没有的话就自动创建一个
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 2. 获取原始文件名并生成新的UUID文件名 (防止不同用户上传同名文件互相覆盖)
            String originalFilename = file.getOriginalFilename();
            // 获取文件后缀 (如 .jpg)
            String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;

            // 3. 将上传的文件保存到本地电脑
            File dest = new File(UPLOAD_DIR + newFileName);
            file.transferTo(dest);

            // 4. 拼接图片的网络访问路径，并返回给前端
            String url = "http://localhost:8080/uploads/" + newFileName;
            return Result.success(url);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}