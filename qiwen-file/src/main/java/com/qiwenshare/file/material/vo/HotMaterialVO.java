package com.qiwenshare.file.material.vo;

import lombok.Data;

/**
 * 热门资料（C02：近 7 天下载量）
 */
@Data
public class HotMaterialVO {
    private String materialId;
    private String title;
    private Long weekDownloads;
}
