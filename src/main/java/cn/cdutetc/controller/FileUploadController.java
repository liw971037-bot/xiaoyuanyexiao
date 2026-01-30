package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Api(tags = "文件上传接口")
@RestController
@Slf4j
public class FileUploadController {

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @Value("${server.port:8080}")
    private String serverPort;

    @ApiOperation("上传图片（通用接口）")
    @PostMapping("/api/common/upload")
    public Result<String> commonUpload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isImageFile(originalFilename)) {
            return Result.error("只支持上传图片文件（jpg、jpeg、png、gif）");
        }

        // 检查文件大小（限制5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("文件大小不能超过5MB");
        }

        try {
            // 获取项目根目录的绝对路径
            String projectPath = System.getProperty("user.dir");
            String absoluteUploadPath = projectPath + File.separator + uploadPath;
            
            // 创建上传目录（按日期分类）
            String dateFolder = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String uploadDir = absoluteUploadPath + File.separator + dateFolder;
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (!created) {
                    log.error("创建目录失败：{}", uploadDir);
                    return Result.error("创建上传目录失败");
                }
            }

            // 生成唯一文件名
            String fileExtension = getFileExtension(originalFilename);
            String newFileName = UUID.randomUUID().toString().replace("-", "") + fileExtension;
            String filePath = uploadDir + File.separator + newFileName;

            // 保存文件
            File destFile = new File(filePath);
            file.transferTo(destFile);

            // 返回访问URL（使用正斜杠）
            String fileUrl = "http://localhost:" + serverPort + "/uploads/" + dateFolder.replace("\\", "/") + "/" + newFileName;

            log.info("文件上传成功：{} -> {}", originalFilename, filePath);
            
            // 直接返回URL字符串
            return Result.ok(fileUrl);

        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    @ApiOperation("上传图片")
    @PostMapping("/api/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isImageFile(originalFilename)) {
            return Result.error("只支持上传图片文件（jpg、jpeg、png、gif）");
        }

        // 检查文件大小（限制5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("文件大小不能超过5MB");
        }

        try {
            // 获取项目根目录的绝对路径
            String projectPath = System.getProperty("user.dir");
            String absoluteUploadPath = projectPath + File.separator + uploadPath;
            
            // 创建上传目录（按日期分类）
            String dateFolder = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String uploadDir = absoluteUploadPath + File.separator + dateFolder;
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (!created) {
                    log.error("创建目录失败：{}", uploadDir);
                    return Result.error("创建上传目录失败");
                }
            }

            // 生成唯一文件名
            String fileExtension = getFileExtension(originalFilename);
            String newFileName = UUID.randomUUID().toString().replace("-", "") + fileExtension;
            String filePath = uploadDir + File.separator + newFileName;

            // 保存文件
            File destFile = new File(filePath);
            file.transferTo(destFile);

            // 返回访问URL（使用正斜杠）
            String fileUrl = "http://localhost:" + serverPort + "/uploads/" + dateFolder.replace("\\", "/") + "/" + newFileName;
            
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("fileName", newFileName);
            result.put("originalName", originalFilename);

            log.info("文件上传成功：{} -> {}", originalFilename, filePath);
            return Result.ok(result);

        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 检查是否为图片文件
     */
    private boolean isImageFile(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        return extension.equals(".jpg") || extension.equals(".jpeg") 
            || extension.equals(".png") || extension.equals(".gif");
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex > 0) {
            return filename.substring(lastDotIndex);
        }
        return "";
    }
}

