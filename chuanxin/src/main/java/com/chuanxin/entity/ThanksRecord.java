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
 * 感谢记录：同一用户对同一资料只能感谢一次
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "thanks_record",
        uniqueConstraints = @UniqueConstraint(name = "uk_thanks", columnNames = {"user_id", "material_id"}))
public class ThanksRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public ThanksRecord(Long userId, Long materialId) {
        this.userId = userId;
        this.materialId = materialId;
    }
}
