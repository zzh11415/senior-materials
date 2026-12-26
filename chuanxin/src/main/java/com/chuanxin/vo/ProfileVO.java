package com.chuanxin.vo;

import com.chuanxin.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 个人信息
 */
@Data
public class ProfileVO {

    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String role;
    private LocalDateTime createdAt;

    public static ProfileVO of(User user, String avatarUrl) {
        ProfileVO vo = new ProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setAvatar(avatarUrl);
        vo.setRole(user.getRole());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
