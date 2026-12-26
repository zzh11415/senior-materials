package com.qiwenshare.file.material.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 感谢记录：(userId, materialId) 唯一
 */
@Data
@TableName("thanks_record")
public class ThanksRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String userId;

    private String materialId;

    private String createTime;
}
