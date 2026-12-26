package com.qiwenshare.file.profile.vo;

import lombok.Data;

/**
 * 个人信息
 */
@Data
public class ProfileVO {
    private String userId;
    private String username;
    private String telephone;
    private String email;
    private String imageUrl;
    private Long roleId;
    private String roleName;
    private String registerTime;
}
