package com.cnpc.shop.standardcommodity.vo.processaudit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流程审核记录表
 *
 * @author lxt
 * @date 2024-12-10 10:59:36
 */
@Data
@ApiModel(value = "流程审核记录表")
public class ProcessAuditRecordPageVO {
    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 业务表id
     */
    @ApiModelProperty(value="业务表id")
    private Long businessId;

    /**
     * 业务表名
     */
    @ApiModelProperty(value="业务表名")
    private String businessTable;

    /**
     * 流程名称
     */
    @ApiModelProperty(value="流程名称")
    private String processName;

    /**
     * 审核人
     */
    @ApiModelProperty(value="审核人")
    private String auditor;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value="审核人全名")
    private String auditorFullName;

    /**
     * 审核人角色
     */
    @ApiModelProperty(value="审核人角色")
    private String auditUserRoleName;

    /**
     * 审核人id
     */
    @ApiModelProperty(value="审核人id")
    private Integer auditorUserId;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String auditStatus;

    /**
     * 审核状态名称
     */
    @ApiModelProperty(value="审核状态名称")
    private String auditStatusName;

    /**
     * 审核备注
     */
    @ApiModelProperty(value="审核备注")
    private String auditRemark;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 填报人部门
     */
    @ApiModelProperty(value = "填报人部门")
    private String createUserDeptName;

}
