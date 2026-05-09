package com.cnpc.shop.purchaseorder.dto.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 开票查询
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@ApiModel(value = "开票查询")
public class InvoiceQuery {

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
     * 发票代码
     */
    @ApiModelProperty(value="发票代码")
    private String invoiceCode;

    /**
     * 发票号码
     */
    @ApiModelProperty(value="发票号码")
    private String invoiceNumber;

    /**
     * 系统内编号
     */
    @ApiModelProperty(value="系统内编号")
    private String serialNumber;

    /**
     * 开票日期
     */
    @ApiModelProperty(value="开票日期开始")
    private LocalDate invoicingDateStart;

    /**
     * 开票日期
     */
    @ApiModelProperty(value="开票日期结束")
    private LocalDate invoicingDateEnd;

    /**
     * 名称
     */
    @ApiModelProperty(value="名称")
    private String invoicingName;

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

}
