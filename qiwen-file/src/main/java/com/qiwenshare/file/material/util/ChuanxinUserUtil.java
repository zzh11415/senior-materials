package com.qiwenshare.file.material.util;

import com.qiwenshare.file.api.IUserService;
import com.qiwenshare.file.domain.user.Role;
import com.qiwenshare.file.material.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 传薪模块的当前用户与角色判断。
 * 公开接口也能通过 token 请求头识别已登录用户。
 */
@Component
public class ChuanxinUserUtil {

    public static final long ADMIN_ROLE_ID = 1L;

    @Resource
    private IUserService userService;

    public String getUserIdOrNull(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        return userService.getUserIdByToken(token);
    }

    public String requireUserId(HttpServletRequest request) {
        String userId = getUserIdOrNull(request);
        if (userId == null) {
            throw BusinessException.unauthorized("请先登录");
        }
        return userId;
    }

    public boolean isAdmin(String userId) {
        if (userId == null) {
            return false;
        }
        List<Role> roles = userService.selectRoleListByUserId(userId);
        for (Role role : roles) {
            if (role.getRoleId() != null && role.getRoleId() == ADMIN_ROLE_ID) {
                return true;
            }
        }
        return false;
    }

    public String requireAdmin(HttpServletRequest request) {
        String userId = requireUserId(request);
        if (!isAdmin(userId)) {
            throw BusinessException.forbidden("需要管理员权限");
        }
        return userId;
    }
}
