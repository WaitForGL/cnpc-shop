package com.cnpc.shop.workorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: EngineerQuery
 * @Author: wangyangyang
 * @Data: 2025/4/21 19:24
 * @Version 1.0
 */
@Data
public class OrderAuditQuery {
    /**
     * 投诉单id
     */
    @ApiModelProperty(value="投诉单id")
    private Long workOrderId;
    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核备注")
    private String auditRemark;
    /**
     * 审核状态:0.驳回，1.通过
     */
    @ApiModelProperty(value="审核状态:0.驳回，1.通过")
    private String auditStatus;
}