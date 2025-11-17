package org.example.newsweb.control;

import jakarta.annotation.Resource;
import org.example.newsweb.result.Result;
import org.example.newsweb.service.ServeImpl.FileUploadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/upload")
public class NewsImageLoad {
    @Resource
    private FileUploadService fileUploadService;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file){
        try{
            String imagePath = fileUploadService.uploadImage(file);
            System.out.print(imagePath);
            return Result.success(imagePath);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
        catch (IOException e) {
            // IO错误（如目录创建失败、文件保存失败）
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            // 其他未知错误
            return Result.error("系统错误: " + e.getMessage());
        }
    }
}
