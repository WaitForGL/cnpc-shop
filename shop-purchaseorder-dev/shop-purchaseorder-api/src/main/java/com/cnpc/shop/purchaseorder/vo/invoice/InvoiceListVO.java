package com.cnpc.shop.purchaseorder.vo.invoice;

import com.baomidou.mybatisplus.annotation.TableField;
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
public class InvoiceListVO {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="id")
    private Long id;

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
     * 供应商联系人
     */
    @ApiModelProperty(value="供应商联系人")
    private String supplierContact;

    /**
     * 供应商联系人手机号
     */
    @ApiModelProperty(value="供应商联系人手机号")
    private String supplierContactPhone;

    /**
     * 发票金额
     */
    @ApiModelProperty(value="发票金额")
    private BigDecimal invoiceAmount;

    /**
     * 申请发票金额
     */
    @ApiModelProperty(value="申请发票金额")
    private BigDecimal applyInvoiceAmount;

    /**
     * 发票类型
     */
    @ApiModelProperty(value="发票类型")
    private String invoiceType;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="发票附件")
    private String invoiceUrls;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 更新人姓名
     */
    @ApiModelProperty(value="更新人姓名")
    private String updatedByFullName;

    /**
     * 开票日期
     */
    @ApiModelProperty(value="开票日期")
    private LocalDate invoicingDate;

    /**
     * 名称
     */
    @ApiModelProperty(value="名称")
    private String invoicingName;

    /**
     * 申请开票日期
     */
    @ApiModelProperty(value="申请开票日期")
    private LocalDate invoicingApplyTime;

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
     * 社会信用代码
     */
    @ApiModelProperty(value="社会信用代码")
    private String socialCreditCode;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="发票附件")
    @TableField(exist = false)
    private List<SupportingDocument> invoiceFileList;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="开票申请流水")
    @TableField(exist = false)
    private List<SettlementInvoiceMapVO> invoiceMaplist;

}
