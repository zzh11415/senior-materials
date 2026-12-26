package com.chuanxin.util;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * 上传文件校验（扩展名 + 大小）
 */
public final class FileValidator {

    /** 禁止上传的可执行/脚本类型 */
    private static final Set<String> BLOCKED = Set.of(
            "exe", "bat", "cmd", "sh", "js", "jsp", "php", "dll", "msi", "com", "scr", "vbs", "jar", "war");

    /** 允许的头像图片类型 */
    private static final Set<String> IMAGE = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    private FileValidator() {
    }

    public static String extension(String filename) {
        if (filename == null) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        return index < 0 ? "" : filename.substring(index + 1).toLowerCase();
    }

    public static void validateMaterial(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "请选择要上传的文件");
        }
        if (file.getSize() > maxSize) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "文件超过大小限制");
        }
        if (BLOCKED.contains(extension(file.getOriginalFilename()))) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "不允许上传该类型的文件");
        }
    }

    public static void validateImage(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "请选择图片");
        }
        if (file.getSize() > maxSize) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "图片超过大小限制");
        }
        if (!IMAGE.contains(extension(file.getOriginalFilename()))) {
            throw new BizException(ResultCode.UPLOAD_INVALID, "只支持 jpg / png / gif / webp / bmp");
        }
    }
}
