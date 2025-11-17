package org.example.newsweb.service.ServeImpl;

import jakarta.annotation.Resource;
import org.example.newsweb.config.FileUploadConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class FileUploadService {
    @Resource
    private FileUploadConfig fileUploadConfig;

    /**
     * 上传图片
     * @param file 前端传来的图片文件
     * @return
     * @throws IOException 文件异常操作
     */
    public String uploadImage(MultipartFile file) throws IOException{
        //判断图片是否为空
        if(file.isEmpty()){
            throw new IllegalArgumentException("文件不能为空");
        }
        //验证文件类型
        String originalFilename = file.getOriginalFilename(); //获取原始名称
        String fileExtension = getFileExtension(originalFilename); //获取扩展名
        if(!isValidImageExtension(fileExtension)){
            throw new IllegalArgumentException("不支持的文件格式，仅支持 jpg, jpeg, png, gif, webp 格式");
        }
        //判断文件大小
        if(file.getSize()>10 * 1024 * 1024){
            throw new IllegalArgumentException("文件超过10M");
        }

        File uploadDir = new File(fileUploadConfig.getImageDir());
        //判断文件目录是否存在
        if(!uploadDir.exists()){
            boolean create = uploadDir.mkdirs();
            if(!create){
                throw new IllegalArgumentException("创建上传目录失败" + fileUploadConfig.getImageDir());
            }
        }
        String newFileName = generateNewFileName(fileExtension);
        File dest = new File(uploadDir,newFileName);
        file.transferTo(dest);
        return fileUploadConfig.getImageUrlPrefix() + newFileName;
    }

    /**
     * 获取文件扩展名
     * @param filename 文件原始名称
     * @return ‘jpg'之类的
     */
    private String getFileExtension(String filename) {
        if(filename == null || filename.lastIndexOf('.') == -1){
            return "";
        }
        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }

    /**
     * 验证是否为图片文件 - 辅助方法
     * @param extension 文件扩展名
     * @return 如果是有效图片格式返回true
     */
    private boolean isValidImageExtension(String extension) {
        return extension.matches("\\.(jpg|jpeg|png|gif|webp|bmp)$");  // 正则表达式匹配
    }

    /**
     * 生成新文件名称
     * @param extension
     * @return 新照片名称
     */
    private String generateNewFileName(String extension) {
        return UUID.randomUUID().toString() + extension;
    }
}
