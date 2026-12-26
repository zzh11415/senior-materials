package com.chuanxin.vo;

import com.chuanxin.entity.User;
import lombok.Data;

/**
 * 用户信息（不含密码）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String role;
    /** 头像可访问 URL（本地 /uploads/** 或七牛域名），未设置时为 null */
    private String avatar;
    private String email;

    public static UserVO from(User user) {
        return from(user, user.getAvatar());
    }

    /**
     * @param avatarUrl 已转换好的可访问 URL，而不是数据库里的存储标识
     */
    public static UserVO from(User user, String avatarUrl) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setAvatar(avatarUrl);
        vo.setEmail(user.getEmail());
        return vo;
    }
}
