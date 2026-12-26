package com.chuanxin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 下载记录：同一用户对同一资料同一天只计一次下载量
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "download_record",
        uniqueConstraints = @UniqueConstraint(name = "uk_download", columnNames = {"user_id", "material_id", "download_date"}))
public class DownloadRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    /** yyyy-MM-dd */
    @Column(name = "download_date", nullable = false, length = 10)
    private String downloadDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public DownloadRecord(Long userId, Long materialId, String downloadDate) {
        this.userId = userId;
        this.materialId = materialId;
        this.downloadDate = downloadDate;
    }
}
