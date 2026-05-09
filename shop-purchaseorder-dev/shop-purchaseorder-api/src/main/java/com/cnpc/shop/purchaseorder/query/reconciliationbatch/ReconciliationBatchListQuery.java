package com.cnpc.shop.purchaseorder.query.reconciliationbatch;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对账批次列表查询入参
 *
 * @author lxt
 */
@Getter
@Setter
@ApiModel(value = "对账批次列表查询入参")
public class ReconciliationBatchListQuery {
    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批次号集合
     */
    @ApiModelProperty(value="对账批次号集合")
    private List<String> reconciliationBatchCodes;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value="对账批名称")
    private String reconciliationBatchName;

    /**
     * 批次状态(-1.创建失败、0.创建中、1.创建完成、2.审核中、3.已完成、4.已驳回)
     */
    @ApiModelProperty(value="批次状态(-1.创建失败、0.创建中、1.创建完成、2.审核中、3.已完成、4.已驳回)")
    private String reconciliationStatus;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 订单确认日期开始
     */
    @ApiModelProperty("订单确认日期开始")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期截止
     */
    @ApiModelProperty("订单确认日期截止")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 创建时间开始
     */
    @ApiModelProperty(value="创建时间开始")
    private LocalDateTime createdTimeStart;

    /**
     * 创建时间结束
     */
    @ApiModelProperty(value="创建时间结束")
    private LocalDateTime createdTimeEnd;

    /**
     * 查询批次状态集合
     */
    @ApiModelProperty(value="查询批次状态集合")
    private List<String> eqReconciliationStatus;

    /**
     * 是否是审核标记
     */
    @ApiModelProperty(value="是否是审核标记")
    private String isAuditFlag;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 删除审批状态 0 待审批  1审批通过 2 审批驳回
     */
    @ApiModelProperty(value="删除审批状态 0 待审批  1审批通过 2 审批驳回")
    private String deleteAuthorizerStatus;
}
