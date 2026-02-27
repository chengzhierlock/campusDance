package com.dancingclub.controller;

import com.dancingclub.common.Result;
import com.dancingclub.dto.UpdateProfileDTO;
import com.dancingclub.service.UserService;
import com.dancingclub.util.UserContext;
import com.dancingclub.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息相关接口")
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/profile")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    public Result<UserVO> getProfile() {
        Long userId = UserContext.getCurrentUserId();
        log.info("获取用户信息，用户ID: {}", userId);
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     *
     * @param updateProfileDTO 更新参数
     * @return 结果
     */
    @PutMapping("/profile")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "更新用户信息", description = "更新当前登录用户的昵称和头像")
    public Result<Void> updateProfile(@RequestBody UpdateProfileDTO updateProfileDTO) {
        Long userId = UserContext.getCurrentUserId();
        log.info("更新用户信息，用户ID: {}, 昵称: {}, 头像: {}", 
                userId, updateProfileDTO.getNickname(), updateProfileDTO.getAvatarUrl());
        userService.updateProfile(userId, updateProfileDTO);
        return Result.success();
    }

    /**
     * 上传头像
     *
     * @param file 头像文件
     * @return 头像URL
     */
    @PostMapping("/avatar")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "上传头像", description = "上传用户头像")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getCurrentUserId();
        log.info("上传头像，用户ID: {}, 文件名: {}", userId, file.getOriginalFilename());

        try {
            // 创建上传目录
            String uploadDir = "uploads/avatars/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID().toString() + extension;

            // 保存文件
            Path filePath = Paths.get(uploadDir + newFilename);
            Files.write(filePath, file.getBytes());

            // 返回文件访问URL
            String avatarUrl = "/uploads/avatars/" + newFilename;
            log.info("头像上传成功，URL: {}", avatarUrl);

            return Result.success(avatarUrl);
        } catch (IOException e) {
            log.error("头像上传失败", e);
            throw new RuntimeException("头像上传失败");
        }
    }
}
