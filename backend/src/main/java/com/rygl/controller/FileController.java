package com.rygl.controller;

import com.rygl.dto.Result;
import com.rygl.entity.User;
import com.rygl.service.UserService;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/upload")
public class FileController {

    @Autowired
    private UserService userService;

    // 服务端口，用于拼接完整URL
    @Value("${server.port:8080}")
    private int port;

    // 上传目录
    private static final String UPLOAD_DIR = "uploads/avatars/";

    /**
     * 上传用户头像
     */
    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestHeader("Authorization") String token,
                                   @RequestParam("file") MultipartFile file) {
        try {
            // 验证登录
            User user = userService.getUserByToken(token);
            if (user == null) {
                return Result.error(401, "未登录或token已过期");
            }

            if (file.isEmpty()) {
                return Result.error("请选择图片文件");
            }

            // 校验文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("仅支持上传图片文件");
            }

            // 校验文件大小（最大2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }

            // 生成文件名：avatar_<userId>_<uuid>.<ext>
            String ext = FileUtil.extName(file.getOriginalFilename());
            if (ext.isEmpty()) ext = "png";
            String fileName = "avatar_" + user.getId() + "_" + IdUtil.fastSimpleUUID() + "." + ext;

            // 确保目录存在
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 保存文件
            File dest = new File(uploadDir, fileName);
            file.transferTo(dest);

            // 返回访问URL
            String avatarUrl = "http://localhost:" + port + "/uploads/avatars/" + fileName;

            Map<String, String> result = new HashMap<>();
            result.put("url", avatarUrl);
            result.put("fileName", fileName);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
