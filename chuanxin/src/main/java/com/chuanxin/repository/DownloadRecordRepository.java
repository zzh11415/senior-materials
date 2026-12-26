package com.chuanxin.repository;

import com.chuanxin.entity.DownloadRecord;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 下载记录（防刷计数）
 */
public interface DownloadRecordRepository extends JpaRepository<DownloadRecord, Long> {

    boolean existsByUserIdAndMaterialIdAndDownloadDate(Long userId, Long materialId, String downloadDate);
}
