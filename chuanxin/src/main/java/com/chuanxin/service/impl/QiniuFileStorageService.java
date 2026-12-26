package com.chuanxin.service.impl;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;
import com.chuanxin.service.FileStorageService;
import com.chuanxin.util.FileValidator;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 七牛云对象存储：配置 chuanxin.storage.type=qiniu 时启用。
 * 密钥通过 qiniu.* 配置项（环境变量 QINIU_ACCESS_KEY 等）注入。
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "chuanxin.storage.type", havingValue = "qiniu")
public class QiniuFileStorageService implements FileStorageService {

    @Value("${qiniu.access-key:}")
    private String accessKey;
    @Value("${qiniu.secret-key:}")
    private String secretKey;
    @Value("${qiniu.bucket:}")
    private String bucket;
    @Value("${qiniu.domain:}")
    private String domain;
    @Value("${qiniu.region:z0}")
    private String regionName;

    @Override
    public String save(MultipartFile file, String dir) {
        checkConfig();
        String ext = FileValidator.extension(file.getOriginalFilename());
        String key = dir + "/" + new SimpleDateFormat("yyyyMM").format(new Date()) + "/"
                + UUID.randomUUID().toString().replace("-", "") + (ext.isEmpty() ? "" : "." + ext);
        Auth auth = Auth.create(accessKey, secretKey);
        String token = auth.uploadToken(bucket);
        try (InputStream in = file.getInputStream()) {
            Response response = new UploadManager(new Configuration(region())).put(in, key, token, null, null);
            if (!response.isOK()) {
                log.error("七牛上传失败：{}", response.bodyString());
                throw new BizException(ResultCode.SERVER_ERROR, "七牛云上传失败");
            }
        } catch (IOException e) {
            throw new BizException(ResultCode.SERVER_ERROR, "七牛云上传失败");
        }
        return key;
    }

    @Override
    public InputStream open(String storedPath) {
        checkConfig();
        try {
            String url = Auth.create(accessKey, secretKey).privateDownloadUrl(domain + "/" + storedPath);
            return new URL(url).openStream();
        } catch (Exception e) {
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
    }

    @Override
    public boolean exists(String storedPath) {
        try (InputStream in = open(storedPath)) {
            return in != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String publicUrl(String storedPath) {
        return domain + "/" + storedPath;
    }

    @Override
    public void delete(String storedPath) {
        checkConfig();
        try {
            Auth auth = Auth.create(accessKey, secretKey);
            new BucketManager(auth, new Configuration(region())).delete(bucket, storedPath);
        } catch (QiniuException e) {
            log.warn("删除七牛文件失败：{}", e.getMessage());
        }
    }

    private void checkConfig() {
        if (accessKey.isBlank() || secretKey.isBlank() || bucket.isBlank()) {
            throw new BizException(ResultCode.SERVER_ERROR, "七牛云配置不完整（QINIU_ACCESS_KEY / QINIU_SECRET_KEY / QINIU_BUCKET）");
        }
    }

    private Region region() {
        return switch (regionName) {
            case "z1" -> Region.region1();
            case "z2" -> Region.region2();
            case "na0" -> Region.regionNa0();
            case "as0" -> Region.regionAs0();
            default -> Region.region0();
        };
    }
}
