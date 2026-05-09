package com.cnpc.shop.purchaseorder.vo.settlement;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单")
public class SettlementAndInvoiceVO {

    /**
     * 结算单编码
     */
    @ApiModelProperty(value = "结算单编码")
    
    private String settlementCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value = "供应商名称")
    
    private String supplierName;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value = "对账批名称")
    
    private String reconciliationBatchName;

    /**
     * 应收金额
     */
    @ApiModelProperty(value = "应收金额")
    
    private BigDecimal amountReceivable;

    /**
     * 到账金额
     */
    @ApiModelProperty(value = "到账金额")
    
    private BigDecimal retrieveMoneyTotal;

    /**
     * 尾差金额
     */
    @ApiModelProperty(value = "尾差金额")
    
    private BigDecimal tailDifference;

    /**
     * 申请开票金额
     */
    @ApiModelProperty(value = "申请开票金额")
    
    private BigDecimal applyInvoiceAmount;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    
    private String remark;

    /**
     * 提交人
     */
    @ApiModelProperty(value = "提交人")
    
    private String applyUserFullName;

    /**
     * 提交开票日期
     */
    @ApiModelProperty(value = "提交开票日期")
    private LocalDate invoicingApplyTime;

    /**
     * 开票金额
     */
    @ApiModelProperty(value = "开票金额")
    
    private BigDecimal invoiceMoneyNum;

    /**
     * 开票日期
     */
    @ApiModelProperty(value = "开票日期")
    private LocalDate invoicingDate;

    

    /**
     * 发票号
     */
    @ApiModelProperty(value = "发票号")
    
    private String invoiceNumber;

    /**
     * 开票人
     */
    @ApiModelProperty(value = "开票人")
    
    private String invoiceUserFullName;
}
