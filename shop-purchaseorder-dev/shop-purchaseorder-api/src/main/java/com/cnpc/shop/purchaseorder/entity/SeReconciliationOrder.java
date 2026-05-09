package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.w3c.dom.stylesheets.LinkStyle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对账批次订单表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@TableName("tb_se_reconciliation_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "对账批次订单表")
public class SeReconciliationOrder extends Model<SeReconciliationOrder> {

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
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 订单数据来源
     */
    @ApiModelProperty(value="订单数据来源")
    private String dataSource;

    /**
     * 采购订单来源
     */
    @ApiModelProperty(value="采购订单来源")
    private String purchaseOrderSource;

    /**
     * 采购订单状态
     */
    @ApiModelProperty(value="采购订单状态")
    private String purchaseOrderStatus;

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
     * 是否内部供应商
     */
    @ApiModelProperty(value="是否内部供应商")
    private String isInternalSupplier;

    /**
     * 供应商等级
     */
    @ApiModelProperty(value="供应商等级")
    private String supplierLevel;

    /**
     * 供应商类型
     */
    @ApiModelProperty(value="供应商类型")
    private String supplierType;

    /**
     * 国内/进口
     */
    @ApiModelProperty(value="国内/进口")
    private String domesticOrImported;

    /**
     * 币种
     */
    @ApiModelProperty(value="币种")
    private String currency;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal totalOrderAmount;

    /**
     * 采购结果类型
     */
    @ApiModelProperty(value="采购结果类型")
    private String procurementResultType;

    /**
     * 采购结果编号
     */
    @ApiModelProperty(value="采购结果编号")
    private String procurementResultNumber;

    /**
     * 采购方案编号
     */
    @ApiModelProperty(value="采购方案编号")
    private String procurementSchemeNumber;

    /**
     * 采购方式
     */
    @ApiModelProperty(value="采购方式")
    private String procurementMethod;

    /**
     * 采购类别
     */
    @ApiModelProperty(value="采购类别")
    private String procurementCategory;

    /**
     * 采购来源
     */
    @ApiModelProperty(value="采购来源")
    private String procurementSource;

    /**
     * 寻源方式
     */
    @ApiModelProperty(value="寻源方式")
    private String sourcingMethod;

    /**
     * 采购模式
     */
    @ApiModelProperty(value="采购模式")
    private String procurementMode;

    /**
     * 工作单类型
     */
    @ApiModelProperty(value="工作单类型")
    private String workOrderType;

    /**
     * 受托单位名称
     */
    @ApiModelProperty(value="受托单位名称")
    private String trusteeUnitName;

    /**
     * 委托单位名称
     */
    @ApiModelProperty(value="委托单位名称")
    private String entrustingUnitName;

    /**
     * 地区公司
     */
    @ApiModelProperty(value="地区公司")
    private String regionCompany;

    /**
     * 地区公司名称
     */
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织
     */
    @ApiModelProperty(value="内部组织")
    private String internalOrganization;

    /**
     * 内部组织名称
     */
    @ApiModelProperty(value="内部组织名称")
    private String internalOrganizationName;

    /**
     * 订单创建日期
     */
    @ApiModelProperty(value="订单创建日期")
    private LocalDateTime orderCreationDate;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String creator;

    /**
     * 订单确认日期
     */
    @ApiModelProperty(value="订单确认日期")
    private LocalDateTime orderConfirmationDate;

    /**
     * 订单取消日期
     */
    @ApiModelProperty(value="订单取消日期")
    private LocalDateTime orderCancellationDate;

    /**
     * 采购计划编号
     */
    @ApiModelProperty(value="采购计划编号")
    private String procurementPlanNumber;

    /**
     * 采购计划行项目号
     */
    @ApiModelProperty(value="采购计划行项目号")
    private String procurementPlanLineItemNumber;

    /**
     * 框架协议编号
     */
    @ApiModelProperty(value="框架协议编号")
    private String frameworkAgreementNumber;

    /**
     * 框架协议行项目号
     */
    @ApiModelProperty(value="框架协议行项目号")
    private String frameworkAgreementLineItemNumber;

    /**
     * 物料等级
     */
    @ApiModelProperty(value="物料等级")
    private String materialLevel;

    /**
     * 物料分类编码
     */
    @ApiModelProperty(value="物料分类编码")
    private String materialCategoryCode;

    /**
     * 物料分类名称
     */
    @ApiModelProperty(value="物料分类名称")
    private String materialCategoryName;

    /**
     * 物料编码
     */
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 计量单位
     */
    @ApiModelProperty(value="计量单位")
    private String measurementUnit;

    /**
     * 数量
     */
    @ApiModelProperty(value="数量")
    private BigDecimal quantity;

    /**
     * 接受数量
     */
    @ApiModelProperty(value="接受数量")
    private BigDecimal acceptedQuantity;

    /**
     * 拒绝数量
     */
    @ApiModelProperty(value="拒绝数量")
    private BigDecimal rejectedQuantity;

    /**
     * 含税单价
     */
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;

    /**
     * 税率
     */
    @ApiModelProperty(value="税率")
    private BigDecimal taxRate;

    /**
     * 运费
     */
    @ApiModelProperty(value="运费")
    private BigDecimal freight;

    /**
     * 杂费
     */
    @ApiModelProperty(value="杂费")
    private BigDecimal miscellaneousFee;

    /**
     * 关税
     */
    @ApiModelProperty(value="关税")
    private BigDecimal tariff;

    /**
     * 保险费
     */
    @ApiModelProperty(value="保险费")
    private BigDecimal insuranceFee;

    /**
     * 其他费用
     */
    @ApiModelProperty(value="其他费用")
    private BigDecimal otherFees;

    /**
     * 行项目总价
     */
    @ApiModelProperty(value="行项目总价")
    private BigDecimal lineItemTotalPrice;

    /**
     * 制造商编码
     */
    @ApiModelProperty(value="制造商编码")
    private String manufacturerCode;

    /**
     * 制造商名称
     */
    @ApiModelProperty(value="制造商名称")
    private String manufacturerName;

    /**
     * 工厂
     */
    @ApiModelProperty(value="工厂")
    private String factory;

    /**
     * 工厂名称
     */
    @ApiModelProperty(value="工厂名称")
    private String factoryName;

    /**
     * 库存地点
     */
    @ApiModelProperty(value="库存地点")
    private String inventoryLocation;

    /**
     * 库存地点名称
     */
    @ApiModelProperty(value="库存地点名称")
    private String inventoryLocationName;

    /**
     * 采购结果名称
     */
    @ApiModelProperty(value="采购结果名称")
    private String procurementResultName;

    /**
     * 草稿时间
     */
    @ApiModelProperty(value="草稿时间")
    private LocalDateTime draftTime;

    /**
     * 公司代码
     */
    @ApiModelProperty(value="公司代码")
    private String companyCode;

    /**
     * ERP采购订单编号
     */
    @ApiModelProperty(value="ERP采购订单编号")
    private String erpPurchaseOrderNumber;

    /**
     * 合同编号
     */
    @ApiModelProperty(value="合同编号")
    private String contractNo;

    /**
     * ERP计划编号
     */
    @ApiModelProperty(value="ERP计划编号")
    private String erpPlanNumber;

    /**
     * 备注
     */
    @ApiModelProperty(value="备注")
    private String remark;

    /**
     * ERP发送时间
     */
    @ApiModelProperty(value="ERP发送时间")
    private LocalDateTime erpSendTime;

    /**
     * es中所用的主键
     */
    @ApiModelProperty(value="es中所用的主键")
    private String orderEsId;

    /**
     * 对账单批次编号
     */
    @ApiModelProperty(value="对账单批次编号")
    private String reconciliationBatchCode;

    /**
     * 对账单批次名称
     */
    @ApiModelProperty(value="对账单批次名称")
    private String reconciliationBatchName;

    /**
     * 对账次数（默认0）
     */
    @ApiModelProperty(value="对账次数（默认0）")
    private Integer reconciliationCount;

    /**
     * 审核状态：-3.待处理，-2.待提交,-1.待审核,0.初审驳回,1.初审通过,2.复审驳回,3.复审通过,4.无需审核
     */
    @ApiModelProperty(value="审核状态：-3.待处理，-2.待提交,-1.待审核,0.初审驳回,1.初审通过,2.复审驳回,3.复审通过,4.无需审核")
    private String auditStatus;

    /**
     * 审核用户名
     */
    @ApiModelProperty(value="审核用户名")
    private String auditUserName;

    /**
     * 审核用户全名
     */
    @ApiModelProperty(value="审核用户全名")
    private String auditFullName;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核意见
     */
    @ApiModelProperty(value="审核意见")
    private String auditRemark;

    /**
     * 应收数量
     */
    @ApiModelProperty(value="应收数量")
    private BigDecimal receivableQuantity;

    /**
     * 售后数量
     */
    @ApiModelProperty(value="售后数量")
    private BigDecimal afterSaleQuantity;

    /**
     * 争议数量
     */
    @ApiModelProperty(value="争议数量")
    private BigDecimal disputeQuantity;

    /**
     * 取消数量
     */
    @ApiModelProperty(value="取消数量")
    private BigDecimal cancelQuantity;

    /**
     * 反馈结果(全部确认、全部取消、部分取消)
     */
    @ApiModelProperty(value="反馈结果(全部确认、全部取消、部分取消)")
    private String feedback;

    /**
     * 上传标识：1.已上传
     */
    @ApiModelProperty(value="上传标识：1.已上传")
    private String uploadFlag;

    /**
     * 附件
     */
    @ApiModelProperty("附件")
    private String reconciliationFilePath;

    /**
     * 附件
     */
    @ApiModelProperty("附件名称")
    private String reconciliationFilePathName;

    /**
     * 未售后货物数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="未售后货物数量")
    private BigDecimal unRefundQuantity;

    /**
     * 类型 OrderReconciliationStatusEnum
     */
    @TableField(exist = false)
    @ApiModelProperty(value="类型")
    private String orderReconciliationStatus;

    /**
     * 订单确认日期开始
     */
    @TableField(exist = false)
    @ApiModelProperty(value="订单确认日期开始")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期截止
     */
    @TableField(exist = false)
    @ApiModelProperty(value="订单确认日期截止")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 增加的售后数量
     */
    @TableField(exist = false)
    @ApiModelProperty(value="增加的售后数量")
    private BigDecimal incrementalAfterSaleQuantity;

    /**
     * 增加的售后数量的交易额
     */
    @TableField(exist = false)
    @ApiModelProperty(value="增加的售后数量的交易额")
    private BigDecimal incrementalAfterSaleTotalPrice;

    /**
     * 增加的售后数量的交易费
     */
    @TableField(exist = false)
    @ApiModelProperty(value="增加的售后数量的交易费")
    private BigDecimal incrementalAfterSaleTransactionFee;
}
