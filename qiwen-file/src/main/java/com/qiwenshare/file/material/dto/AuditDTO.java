package com.qiwenshare.file.material.dto;

import lombok.Data;

/**
 * 管理员审核资料
 */
@Data
public class AuditDTO {
    private String materialId;
    /** 0 恢复上架，1 下架 */
    private Integer status;
    private String reason;
}
