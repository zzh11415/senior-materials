package com.qiwenshare.file.profile.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.material.util.ChuanxinUserUtil;
import com.qiwenshare.file.profile.dto.EmailCodeDTO;
import com.qiwenshare.file.profile.dto.ProfileDTO;
import com.qiwenshare.file.profile.dto.ResetPasswordDTO;
import com.qiwenshare.file.profile.service.ProfileService;
import com.qiwenshare.file.profile.vo.ProfileVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;

/**
 * 个人信息、头像、退出、邮箱验证码、找回密码
 */
@RestController
@RequestMapping("/user")
public class ProfileController {

    @Resource
    private ProfileService profileService;
    @Resource
    private ChuanxinUserUtil userUtil;

    @GetMapping("/profile")
    public RestResult<ProfileVO> profile(HttpServletRequest request) {
        return RestResult.success().data(profileService.profile(userUtil.requireUserId(request)));
    }

    @PutMapping("/profile")
    public RestResult<Object> updateProfile(@RequestBody ProfileDTO dto, HttpServletRequest request) {
        profileService.updateProfile(userUtil.requireUserId(request), dto);
        return RestResult.success().message("保存成功");
    }

    @PostMapping("/avatar")
    public RestResult<Object> avatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        String imageUrl = profileService.uploadAvatar(file, userUtil.requireUserId(request));
        return RestResult.success().data(Collections.singletonMap("imageUrl", imageUrl));
    }

    @GetMapping("/avatar/{userId}")
    public void getAvatar(@PathVariable("userId") String userId, HttpServletResponse response) {
        profileService.avatar(userId, response);
    }

    @PostMapping("/logout")
    public RestResult<Object> logout() {
        return RestResult.success().message("已退出");
    }

    @PostMapping("/email/code")
    public RestResult<Object> emailCode(@RequestBody EmailCodeDTO dto) {
        return RestResult.success().data(profileService.sendEmailCode(dto.getEmail(), dto.getScene()));
    }

    @PostMapping("/resetPassword")
    public RestResult<Object> resetPassword(@RequestBody ResetPasswordDTO dto) {
        profileService.resetPassword(dto.getEmail(), dto.getCode(), dto.getNewPassword());
        return RestResult.success().message("密码已重置，请重新登录");
    }
}
