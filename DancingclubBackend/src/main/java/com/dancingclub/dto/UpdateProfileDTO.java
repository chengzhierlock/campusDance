package com.dancingclub.dto;

import lombok.Data;

/**
 * 更新个人信息DTO
 */
@Data
public class UpdateProfileDTO {

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;
}
