package com.cnpc.shop.standardcommodity.query.processaudit;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Created by lxt
 * @description 审核记录查询条件
 * @date Created in 2024/12/15 13:12
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class AuditRecordPageQuery {

    /**
     * 提报单号
     */
    @ApiModelProperty(value = "提报单号")
    private String purchaseRecord;

    /**
     * 审核人
     */
    @ApiModelProperty(value = "审核人")
    private String auditor;

    /**
     * 审核人全名
     */
    @ApiModelProperty(value = "审核人全名")
    private String auditorFullName;

    /**
     * 审核人id
     */
    @ApiModelProperty(value = "审核人id")
    private Integer auditorUserId;

    /**
     * 审核时间开始
     */
    @ApiModelProperty(value = "审核时间开始")
    private LocalDateTime auditTimeStart;

    /**
     * 审核时间开始
     */
    @ApiModelProperty(value = "审核时间结束")
    private LocalDateTime auditTimeEnd;

    /**
     * 审核阶段
     */
    @ApiModelProperty(value = "审核阶段:1.运营机构初审、2.运营机构复核、3.组长单位初审")
    private String auditStage;

    /**
     * 审核状态列表
     */
    @ApiModelProperty(value = "审核状态列表")
    @Null(message = "审核状态列表不能传值")
    private List<String> eqAuditStatuses;
}
