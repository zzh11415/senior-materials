package com.chuanxin.service;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * 获取当前登录用户（会话登录）
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User require(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new BizException(ResultCode.UNAUTHORIZED));
    }

    public Long requireId(Authentication authentication) {
        return require(authentication).getId();
    }
}
