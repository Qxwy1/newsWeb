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
        if(file.isEmpty()){
            throw new IllegalArgumentException("文件不能为空");
        }
        /* getOriginalFilename() 可能为null（客户端未发送文件名），需防御 */
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        String fileExtension = getFileExtension(originalFilename);
        if(!isValidImageExtension(fileExtension)){
            throw new IllegalArgumentException("不支持的文件格式，仅支持 jpg, jpeg, png, gif, webp, bmp 格式");
        }
        /* 通过文件头魔术字节校验真实类型，防止.exe改名为.jpg绕过扩展名校验 */
        if (!isValidImageMagicBytes(file, fileExtension)) {
            throw new IllegalArgumentException("文件内容与扩展名不匹配");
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
     * 通过读取文件头魔术字节校验是否为真实图片
     */
    private boolean isValidImageMagicBytes(MultipartFile file, String extension) throws IOException {
        byte[] header = new byte[12];
        int read = file.getInputStream().read(header, 0, 12);
        // JPEG: FF D8 FF
        if (extension.matches("\\.(jpg|jpeg)$")) {
            return read >= 3 && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
        }
        // PNG: 89 50 4E 47
        if (extension.equals(".png")) {
            return read >= 4 && (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47;
        }
        // GIF: 47 49 46 38
        if (extension.equals(".gif")) {
            return read >= 4 && header[0] == 0x47 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x38;
        }
        // WebP: RIFF....WEBP (52 49 46 46 xx xx xx xx 57 45 42 50)
        if (extension.equals(".webp")) {
            return read >= 12 && header[0] == 0x52 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x46
                    && header[8] == 0x57 && header[9] == 0x45 && header[10] == 0x42 && header[11] == 0x50;
        }
        // BMP: 42 4D
        if (extension.equals(".bmp")) {
            return read >= 2 && header[0] == 0x42 && header[1] == 0x4D;
        }
        return false;
    }

    /**
     * 获取文件扩展名
     * @param filename 文件原始名称
     * @return ‘jpg’之类的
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
