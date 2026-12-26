package com.qiwenshare.file.profile.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.common.util.HashUtils;
import com.qiwenshare.common.util.PasswordUtil;
import com.qiwenshare.file.domain.user.Role;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.mapper.UserMapper;
import com.qiwenshare.file.material.exception.BusinessException;
import com.qiwenshare.file.profile.domain.EmailCode;
import com.qiwenshare.file.profile.dto.ProfileDTO;
import com.qiwenshare.file.profile.mapper.EmailCodeMapper;
import com.qiwenshare.file.profile.vo.ProfileVO;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 个人信息、头像、邮箱验证码、找回密码。
 */
@Service
public class ProfileService {

    private static final long CODE_TTL = 5 * 60 * 1000L;
    private static final long SEND_INTERVAL = 60 * 1000L;
    private static final long AVATAR_MAX = 10 * 1024 * 1024L;
    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final List<String> IMAGE_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "bmp");

    @Resource
    private UserMapper userMapper;
    @Resource
    private EmailCodeMapper emailCodeMapper;
    @Resource
    private MailService mailService;

    @Value("${chuanxin.upload-path:./data/material}")
    private String uploadPath;

    // ------------------------------------------------------------ 个人信息

    public ProfileVO profile(String userId) {
        UserBean user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        ProfileVO vo = new ProfileVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setTelephone(user.getTelephone());
        vo.setEmail(user.getEmail());
        vo.setImageUrl(user.getImageUrl());
        vo.setRegisterTime(user.getRegisterTime());
        List<Role> roles = userMapper.selectRoleListByUserId(userId);
        if (roles != null && !roles.isEmpty()) {
            vo.setRoleId(roles.get(0).getRoleId());
            vo.setRoleName(roles.get(0).getRoleName());
        }
        return vo;
    }

    public void updateProfile(String userId, ProfileDTO dto) {
        UserBean user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw BusinessException.badRequest("用户名不能为空");
        }
        if (dto.getUsername().length() > 20) {
            throw BusinessException.badRequest("用户名最多 20 字");
        }
        if (StringUtils.isNotBlank(dto.getEmail()) && !dto.getEmail().matches(EMAIL_REGEX)) {
            throw BusinessException.badRequest("邮箱格式不正确");
        }
        user.setUsername(dto.getUsername().trim());
        user.setEmail(StringUtils.isBlank(dto.getEmail()) ? null : dto.getEmail().trim());
        userMapper.updateById(user);
    }

    // ------------------------------------------------------------ 头像

    public String uploadAvatar(MultipartFile file, String userId) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择图片");
        }
        if (file.getSize() > AVATAR_MAX) {
            throw BusinessException.badRequest("头像不能超过 10MB");
        }
        String original = file.getOriginalFilename();
        String extend = FilenameUtils.getExtension(original == null ? "" : original).toLowerCase();
        if (!IMAGE_EXT.contains(extend)) {
            throw BusinessException.badRequest("头像只支持 jpg / png / gif / webp / bmp");
        }
        UserBean user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        String dateDir = "avatar/" + new SimpleDateFormat("yyyyMM").format(new Date());
        File dir = new File(uploadPath, dateDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException(500, "创建目录失败");
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extend;
        File dest = new File(dir, storedName);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException(500, "保存头像失败：" + e.getMessage());
        }
        user.setImageUrl(dateDir + "/" + storedName);
        userMapper.updateById(user);
        return user.getImageUrl();
    }

    public void avatar(String userId, HttpServletResponse response) {
        UserBean user = userMapper.selectById(userId);
        if (user == null || StringUtils.isBlank(user.getImageUrl())) {
            throw BusinessException.notFound("头像不存在");
        }
        File file = resolveFile(user.getImageUrl());
        if (!file.exists()) {
            throw BusinessException.notFound("头像不存在");
        }
        String extend = FilenameUtils.getExtension(file.getName()).toLowerCase();
        response.setContentType(imageMime(extend));
        response.setHeader("Cache-Control", "public, max-age=60");
        try (InputStream in = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
            IOUtils.copy(in, out);
            out.flush();
        } catch (IOException e) {
            throw new BusinessException(500, "头像读取失败");
        }
    }

    private String imageMime(String extend) {
        switch (extend) {
            case "png": return "image/png";
            case "gif": return "image/gif";
            case "webp": return "image/webp";
            case "bmp": return "image/bmp";
            default: return "image/jpeg";
        }
    }

    // ------------------------------------------------------------ 邮箱验证码 / 找回密码

    public Map<String, Object> sendEmailCode(String email, String scene) {
        if (StringUtils.isBlank(email) || !email.matches(EMAIL_REGEX)) {
            throw BusinessException.badRequest("邮箱格式不正确");
        }
        String finalScene = "bind".equals(scene) ? "bind" : "reset";
        if ("bind".equals(finalScene) && userMapper.selectCount(new LambdaQueryWrapper<UserBean>()
                .eq(UserBean::getEmail, email)) > 0) {
            // 绑定邮箱允许重复，这里不做限制
        }
        EmailCode last = emailCodeMapper.selectOne(new LambdaQueryWrapper<EmailCode>()
                .eq(EmailCode::getEmail, email)
                .eq(EmailCode::getScene, finalScene)
                .orderByDesc(EmailCode::getId)
                .last("limit 1"));
        long now = System.currentTimeMillis();
        if (last != null && last.getExpireTime() != null && now - (last.getExpireTime() - CODE_TTL) < SEND_INTERVAL) {
            throw BusinessException.conflict("发送太频繁，请 1 分钟后再试");
        }
        String code = String.valueOf((int) (Math.random() * 900000) + 100000);
        EmailCode emailCode = new EmailCode();
        emailCode.setEmail(email);
        emailCode.setCode(code);
        emailCode.setScene(finalScene);
        emailCode.setExpireTime(now + CODE_TTL);
        emailCode.setUsed(0);
        emailCode.setCreateTime(DateUtil.getCurrentTime());
        emailCodeMapper.insert(emailCode);

        mailService.sendCode(email, code);

        Map<String, Object> result = new HashMap<>();
        result.put("sent", true);
        result.put("expireSeconds", CODE_TTL / 1000);
        if (!mailService.isConfigured()) {
            // 未配置 SMTP：演示模式，直接把验证码返回给前端
            result.put("demoCode", code);
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String email, String code, String newPassword) {
        if (StringUtils.isBlank(email) || StringUtils.isBlank(code)) {
            throw BusinessException.badRequest("参数错误");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw BusinessException.badRequest("密码长度 6-20 位");
        }
        EmailCode emailCode = emailCodeMapper.selectOne(new LambdaQueryWrapper<EmailCode>()
                .eq(EmailCode::getEmail, email)
                .eq(EmailCode::getScene, "reset")
                .eq(EmailCode::getUsed, 0)
                .orderByDesc(EmailCode::getId)
                .last("limit 1"));
        if (emailCode == null || emailCode.getExpireTime() == null || emailCode.getExpireTime() < System.currentTimeMillis()) {
            throw BusinessException.badRequest("验证码已过期，请重新获取");
        }
        if (!emailCode.getCode().equals(code)) {
            throw BusinessException.badRequest("验证码错误");
        }
        List<UserBean> users = userMapper.selectList(new LambdaQueryWrapper<UserBean>().eq(UserBean::getEmail, email));
        if (users.isEmpty()) {
            throw BusinessException.notFound("该邮箱没有关联账号");
        }
        if (users.size() > 1) {
            throw BusinessException.conflict("该邮箱关联多个账号，请联系管理员");
        }
        UserBean user = users.get(0);
        String salt = PasswordUtil.getSaltValue();
        user.setSalt(salt);
        user.setPassword(HashUtils.hashHex("MD5", newPassword, salt, 1024));
        userMapper.updateById(user);

        emailCode.setUsed(1);
        emailCodeMapper.updateById(emailCode);
    }

    private File resolveFile(String relativePath) {
        try {
            File root = new File(uploadPath).getCanonicalFile();
            File file = new File(root, relativePath).getCanonicalFile();
            if (!file.getPath().startsWith(root.getPath() + File.separator)) {
                throw BusinessException.forbidden("非法文件路径");
            }
            return file;
        } catch (IOException e) {
            throw new BusinessException(500, "文件路径错误");
        }
    }
}
