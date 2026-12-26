package com.qiwenshare.file.material.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 下载记录：防刷计数用，(userId, materialId, downloadDate) 唯一
 */
@Data
@TableName("download_record")
public class DownloadRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String userId;

    private String materialId;

    /** yyyy-MM-dd */
    private String downloadDate;

    private String createTime;
}
