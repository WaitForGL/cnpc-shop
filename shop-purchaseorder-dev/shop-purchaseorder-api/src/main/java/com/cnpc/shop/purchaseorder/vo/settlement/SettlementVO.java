package com.cnpc.shop.purchaseorder.vo.settlement;

import com.baomidou.mybatisplus.annotation.*;
import com.cnpc.shop.purchaseorder.entity.SeRefund;
import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import com.cnpc.shop.purchaseorder.vo.invoice.SettlementInvoiceMapVO;
import com.cnpc.shop.purchaseorder.vo.retrievemoney.SettlementRetrieveMapVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单")
public class SettlementVO {
    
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
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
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
     * 供应商邮箱
     */
    @ApiModelProperty(value="供应商邮箱")
    private String supplierEmail;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value="对账批名称")
    private String reconciliationBatchName;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal settleTotalOrderAmount;

    /**
     * 税率
     */
    @ApiModelProperty(value="税率")
    private BigDecimal taxRate;


    /**
     * 应收金额
     */
    @ApiModelProperty(value="应收金额")
    private BigDecimal amountReceivable;

    /**
     * 未回款金额
     */
    @ApiModelProperty(value="未回款金额")
    private BigDecimal notRetrieveMoneyTotal;

    /**
     * 回款金额
     */
    @ApiModelProperty(value="回款金额")
    private BigDecimal retrieveMoneyTotal;

    /**
     * 回款状态
     */
    @ApiModelProperty(value="回款状态")
    private String retrieveMoneyStatus;


    /**
     * 回款备注
     */
    @ApiModelProperty(value="回款备注")
    private String retrieveRemark;

    /**
     * 回款附件
     */
    @ApiModelProperty(value="回款附件")
    private String retrieveFile;

    /**
     * 回款附件列表
     */
    @ApiModelProperty(value="回款附件列表")
    private List<SupportingDocument> retrieveFileList;

    /**
     * 开票金额
     */
    @ApiModelProperty(value="开票金额")
    private BigDecimal invoicingMoneyTotal;

    /**
     * 未开票金额
     */
    @ApiModelProperty(value="未开票金额")
    private BigDecimal notInvoicingMoneyTotal;

    /**
     * 开票状态
     */
    @ApiModelProperty(value="开票状态")
    private String invoicingStatus;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 尾差金额
     */
    @ApiModelProperty(value="尾差金额")
    private BigDecimal tailDifference;

    /**
     * 创建状态：0.创建中 1.创建成功 2.创建失败
     */
    @ApiModelProperty(value="创建状态：0.创建中 1.创建成功 2.创建失败")
    private String createStatus;

    /**
     * 提交开票状态【0未提  1已提】
     */
    @ApiModelProperty(value="提交开票状态【0未提、1已提】")
    private String applyInvoiceStatus;

    /**
     * 更新人姓名
     */
    @ApiModelProperty(value="更新人姓名")
    private String updatedByFullName;

    @ApiModelProperty(value="回款单流水")
    private List<SettlementRetrieveMapVO> retrieveMapList;

    @ApiModelProperty(value="开票申请流水")
    private List<SettlementInvoiceMapVO> invoiceMaplist;

    @ApiModelProperty(value="退款详情")
    private List<SeRefund> refundDetails;
}
