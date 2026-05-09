package com.cnpc.shop.purchaseorder.query.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 开票申请列表查询
 *
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
@Data
@ApiModel(value = "开票申请列表查询")
public class InvoiceApplyListQuery{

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
     * 系统内编号
     */
    @ApiModelProperty(value="系统内编号")
    private String serialNumber;

    /**
     * 名称
     */
    @ApiModelProperty(value="名称")
    private String invoicingName;

    /**
     * 开票申请日期开始
     */
    @ApiModelProperty(value="开票申请日期开始")
    private LocalDate invoicingApplyTimeStart;

    /**
     * 开票申请日期结束
     */
    @ApiModelProperty(value="开票申请日期结束")
    private LocalDate invoicingApplyTimeEnd;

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
     * 发票申请状态：提交开票、部分开票、全部开票
     */
    @ApiModelProperty(value="发票申请状态：提交开票、部分开票、全部开票")
    private String applyFlag;

}
