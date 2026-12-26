package com.chuanxin.dto;

import lombok.Data;

/**
 * 管理员审核资料：status 0 恢复上架 / 1 下架（下架必须填写原因）
 */
@Data
public class AuditDto {

    private Integer status;

    private String reason;
}
