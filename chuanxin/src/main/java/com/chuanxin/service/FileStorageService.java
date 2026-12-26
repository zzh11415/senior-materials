package com.chuanxin.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件存储抽象：本地磁盘（默认）或七牛云。
 * 数据库只保存返回的存储标识，不保存文件本体。
 */
public interface FileStorageService {

    /**
     * 保存文件
     *
     * @param file 上传文件
     * @param dir  业务目录，如 material / avatar
     * @return 存储标识（本地相对路径或七牛 key）
     */
    String save(MultipartFile file, String dir);

    /** 读取文件内容 */
    InputStream open(String storedPath);

    boolean exists(String storedPath);

    /** 可直接访问的 URL（本地 /uploads/**，七牛为绑定域名） */
    String publicUrl(String storedPath);

    void delete(String storedPath);
}
