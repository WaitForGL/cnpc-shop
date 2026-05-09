package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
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
 * @author lxt
 * @date 2025-10-30 09:32:28
 */
@Data
@TableName("tb_se_invoice_apply")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "开票")
public class SeInvoiceApply extends Model<SeInvoiceApply> {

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
    @TableField(exist = false)
    private String supplierName;

    /**
     * 供应商联系人
     */
    @ApiModelProperty(value="供应商联系人")
    @TableField(exist = false)
    private String supplierContact;

    /**
     * 供应商联系人邮箱
     */
    @ApiModelProperty(value="供应商联系人邮箱")
    @TableField(exist = false)
    private String supplierEmail;

    /**
     * 供应商联系人手机号
     */
    @ApiModelProperty(value="供应商联系人手机号")
    @TableField(exist = false)
    private String supplierContactPhone;

    /**
     * 申请开票金额
     */
    @ApiModelProperty(value="申请开票金额")
    private BigDecimal applyInvoiceAmount;

    /**
     * 发票总金额
     */
    @ApiModelProperty(value="发票总金额")
    private BigDecimal invoiceAmountTotal;

    /**
     * 发票使用金额
     */
    @ApiModelProperty(value="发票使用金额")
    @TableField(exist = false)
    private BigDecimal invoiceAmountUsed;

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
     * 名称
     */
    @ApiModelProperty(value="名称")
    private String invoicingName;

    /**
     * 开票申请时间
     */
    @ApiModelProperty(value="开票申请时间")
    private LocalDate invoicingApplyTime;

    /**
     * 系统内编号
     */
    @ApiModelProperty(value="系统内编号")
    private String serialNumber;

    /**
     * 发票申请状态：提交开票、部分开票、全部开票
     */
    @ApiModelProperty(value="发票申请状态：提交开票、部分开票、全部开票")
    private String applyFlag;


    /**
     * 上传文件附件
     */
    @ApiModelProperty(value = "上传文件附件")
    private String applyFileUrls;

    /**
     * 发票列表
     */
    @ApiModelProperty(value="发票列表")
    @TableField(exist = false)
    private List<SeInvoice> invoiceList;

    /**
     * 上传文件附件对象列表
     */
    @ApiModelProperty(value = "上传文件附件对象列表")
    @TableField(exist = false)
    private List<SupportingDocument> applyFileUrlList;


    /**
     * 社会信用代码
     */
    @ApiModelProperty(value="社会信用代码")
    @TableField(exist = false)
    private String socialCreditCode;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;


    /**
     * 结算单Id
     */
    @ApiModelProperty(value = "结算单Id")
    private Long settlementId;

}
