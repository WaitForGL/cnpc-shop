package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@TableName("tb_se_invoice")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "开票")
public class SeInvoice extends Model<SeInvoice> {

    private static final long serialVersionUID = 1L;

    
    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 主键Id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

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
     * 供应商联系人邮箱
     */
    @ApiModelProperty(value="供应商联系人邮箱")
    private String supplierEmail;

    /**
     * 发票金额
     */
    @ApiModelProperty(value="发票金额")
    private BigDecimal invoiceAmount;

    /**
     * 已使用发票金额
     */
    @ApiModelProperty(value="已使用发票金额")
    private BigDecimal usedInvoiceAmount;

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
     * 发票申请id
     */
    @ApiModelProperty(value="发票申请id")
    private Long invoiceApplyId;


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
     * 发票分配流水
     */
    @ApiModelProperty(value="发票分配流水")
    @TableField(exist = false)
    private List<SettlementInvoiceMapVO> invoiceMaplist;

}
