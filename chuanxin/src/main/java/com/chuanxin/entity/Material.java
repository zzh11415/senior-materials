package com.chuanxin.entity;

import com.chuanxin.enums.MaterialStatus;
import com.chuanxin.enums.MaterialType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 资料：数据库只存文件路径/大小，文件本体在磁盘或七牛云
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "material")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private Long courseId;

    /** 1 笔记 2 真题 3 课件 4 经验贴 5 其他（见 MaterialType） */
    @Column(nullable = false)
    private Integer type;

    @Column(length = 50)
    private String major;

    @Column(length = 20)
    private String grade;

    @Column(length = 1000)
    private String description;

    /** 存储标识：本地相对路径（material/202612/xxx.pdf）或七牛云 key */
    @Column(nullable = false, length = 500)
    private String fileUrl;

    /** 原始文件名 */
    @Column(nullable = false, length = 255)
    private String fileName;

    @Column(length = 20)
    private String extendName;

    private Long fileSize;

    @Column(nullable = false)
    private Long uploaderId;

    @Column(nullable = false)
    private Integer downloadCount = 0;

    @Column(nullable = false)
    private Integer thanksCount = 0;

    /** 0 上架 1 已下架（见 MaterialStatus） */
    @Column(nullable = false)
    private Integer status = MaterialStatus.ONLINE.getCode();

    @Column(length = 255)
    private String offlineReason;

    private Long offlineUserId;

    private LocalDateTime offlineTime;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String typeName() {
        return MaterialType.of(this.type).getDesc();
    }
}
