package com.chuanxin.web;

import com.chuanxin.common.BizException;
import com.chuanxin.common.Result;
import com.chuanxin.common.ResultCode;
import com.chuanxin.dto.PasswordChangeDto;
import com.chuanxin.dto.ProfileUpdateDto;
import com.chuanxin.entity.User;
import com.chuanxin.repository.UserRepository;
import com.chuanxin.service.CurrentUserService;
import com.chuanxin.service.FileStorageService;
import com.chuanxin.util.FileValidator;
import com.chuanxin.vo.ProfileVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 个人信息：查看/修改资料、头像、修改密码（/api/me/** 需登录）
 */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeProfileApiController {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Value("${chuanxin.avatar-max-size:10485760}")
    private long avatarMaxSize;

    @GetMapping("/profile")
    public Result<ProfileVO> profile(Authentication authentication) {
        return Result.ok(toVO(currentUserService.require(authentication)));
    }

    @PutMapping("/profile")
    public Result<ProfileVO> updateProfile(@Valid @RequestBody ProfileUpdateDto dto,
                                           Authentication authentication) {
        User user = currentUserService.require(authentication);
        if (dto.getEmail() != null && !dto.getEmail().isBlank()
                && !dto.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new BizException(ResultCode.EMAIL_TAKEN);
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail().isBlank() ? null : dto.getEmail());
        }
        userRepository.save(user);
        return Result.ok(toVO(user));
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> avatar(@RequestParam("file") MultipartFile file,
                                              Authentication authentication) {
        FileValidator.validateImage(file, avatarMaxSize);
        User user = currentUserService.require(authentication);
        String stored = fileStorageService.save(file, "avatar");
        user.setAvatar(stored);
        userRepository.save(user);
        return Result.ok(Map.of("avatar", fileStorageService.publicUrl(stored)));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeDto dto,
                                       Authentication authentication) {
        User user = currentUserService.require(authentication);
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PASSWORD_MISMATCH);
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        return Result.ok();
    }

    private ProfileVO toVO(User user) {
        String avatarUrl = user.getAvatar() == null ? null : fileStorageService.publicUrl(user.getAvatar());
        return ProfileVO.of(user, avatarUrl);
    }
}
