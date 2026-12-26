package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.MaterialService;
import com.chuanxin.vo.MaterialVO;
import com.chuanxin.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前用户相关接口（/api/me/** 需登录）
 */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final MaterialService materialService;
    private final UserRepository userRepository;

    @GetMapping("/materials")
    public Result<PageResult<MaterialVO>> myMaterials(@RequestParam(required = false) Integer status,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      Authentication authentication) {
        Long userId = userRepository.findByUsername(authentication.getName())
                .map(User::getId)
                .orElseThrow(() -> new BizException(ResultCode.UNAUTHORIZED));
        return Result.ok(materialService.my(userId, status, page, size));
    }
}
