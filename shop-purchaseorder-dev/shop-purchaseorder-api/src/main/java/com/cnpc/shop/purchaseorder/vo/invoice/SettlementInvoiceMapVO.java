package com.cnpc.shop.purchaseorder.vo.invoice;

import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "开票申请流水")
public class SettlementInvoiceMapVO {
    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 结算单Id
     */
    @ApiModelProperty(value="结算单Id")
    private Long settlementId;

    /**
     * 结算单编码
     */
    @ApiModelProperty(value="结算单编码")
    private String settlementCode;

    /**
     * 结算单名称
     */
    @ApiModelProperty(value="结算单名称")
    private String settlementName;

    /**
     * 发票Id
     */
    @ApiModelProperty(value="发票Id")
    private Long invoiceId;

    /**
     * 开票申请流水号
     */
    @ApiModelProperty(value="开票申请流水号")
    private String serialNumber;

    /**
     * 开票申请名称
     */
    @ApiModelProperty(value="开票名称")
    private String invoicingName;


    /**
     * 开票金额
     */
    @ApiModelProperty(value="开票金额")
    private BigDecimal invoiceMoneyNum;

    /**
     * 开票日期
     */
    @ApiModelProperty(value="开票日期")
    private LocalDate invoicingDate;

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
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="发票附件")
    private String invoiceUrls;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="发票附件")
    private List<SupportingDocument> invoiceFileList;

}
