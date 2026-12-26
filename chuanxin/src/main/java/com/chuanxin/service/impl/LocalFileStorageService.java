package com.chuanxin.service.impl;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.service.FileStorageService;
import com.chuanxin.util.FileValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 本地磁盘存储（默认）：${chuanxin.upload-path}/{业务目录}/yyyyMM/uuid.ext
 */
@Service
@ConditionalOnProperty(name = "chuanxin.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    @Value("${chuanxin.upload-path:./data/upload}")
    private String uploadPath;

    @Override
    public String save(MultipartFile file, String dir) {
        String ext = FileValidator.extension(file.getOriginalFilename());
        String subDir = dir + "/" + new SimpleDateFormat("yyyyMM").format(new Date());
        File folder = new File(uploadPath, subDir);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new BizException(ResultCode.SERVER_ERROR, "创建存储目录失败");
        }
        String name = UUID.randomUUID().toString().replace("-", "") + (ext.isEmpty() ? "" : "." + ext);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, new File(folder, name).toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BizException(ResultCode.SERVER_ERROR, "保存文件失败");
        }
        return subDir + "/" + name;
    }

    @Override
    public InputStream open(String storedPath) {
        File file = resolve(storedPath);
        if (!file.exists()) {
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            return new FileInputStream(file);
        } catch (FileNotFoundException e) {
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
    }

    @Override
    public boolean exists(String storedPath) {
        return resolve(storedPath).exists();
    }

    @Override
    public String publicUrl(String storedPath) {
        return "/uploads/" + storedPath;
    }

    @Override
    public void delete(String storedPath) {
        File file = resolve(storedPath);
        if (file.exists() && !file.delete()) {
            file.deleteOnExit();
        }
    }

    /** 防目录穿越 */
    private File resolve(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            File root = new File(uploadPath).getCanonicalFile();
            File file = new File(root, storedPath).getCanonicalFile();
            if (!file.getPath().startsWith(root.getPath() + File.separator)) {
                throw new BizException(ResultCode.FORBIDDEN, "非法文件路径");
            }
            return file;
        } catch (IOException e) {
            throw new BizException(ResultCode.SERVER_ERROR, "文件路径错误");
        }
    }
}
