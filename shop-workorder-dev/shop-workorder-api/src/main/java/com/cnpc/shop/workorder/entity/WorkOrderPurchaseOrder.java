package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单采购订单表
 *
 * @author yangmingquan
 * @date 2025-05-20 08:31:44
 */
@Data
@TableName("tb_work_order_purchase_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "工单采购订单表")
public class WorkOrderPurchaseOrder extends Model<WorkOrderPurchaseOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * 删除字段
     */
    @TableLogic
    @ApiModelProperty(value = "删除字段")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value = "乐观锁")
    private Integer revision;

    /**
     * 工单id
     */
    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    /**
     * 工单编号
     */
    @ApiModelProperty(value = "工单编号")
    private String workOrderCode;

    /**
     * 采购订单id
     */
    @ApiModelProperty(value = "采购订单id")
    private String purchaseOrderId;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value = "行项目号")
    private String lineItemNo;

    /**
     * 采购订单来源
     */
    @ApiModelProperty(value = "采购订单来源")
    private String purchaseOrderSource;

    /**
     * 采购订单状态
     */
    @ApiModelProperty(value = "采购订单状态")
    private String purchaseOrderStatus;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 是否内部供应商
     */
    @ApiModelProperty(value = "是否内部供应商")
    private String isInternalSupplier;

    /**
     * 供应商等级
     */
    @ApiModelProperty(value = "供应商等级")
    private String supplierLevel;

    /**
     * 供应商类型
     */
    @ApiModelProperty(value = "供应商类型")
    private String supplierType;

    /**
     * 国内/进口
     */
    @ApiModelProperty(value = "国内/进口")
    private String domesticOrImported;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalOrderAmount;

    /**
     * 采购结果类型
     */
    @ApiModelProperty(value = "采购结果类型")
    private String procurementResultType;

    /**
     * 采购结果编号
     */
    @ApiModelProperty(value = "采购结果编号")
    private String procurementResultNumber;

    /**
     * 采购方案编号
     */
    @ApiModelProperty(value = "采购方案编号")
    private String procurementSchemeNumber;

    /**
     * 采购方式
     */
    @ApiModelProperty(value = "采购方式")
    private String procurementMethod;

    /**
     * 采购类别
     */
    @ApiModelProperty(value = "采购类别")
    private String procurementCategory;

    /**
     * 采购来源
     */
    @ApiModelProperty(value = "采购来源")
    private String procurementSource;

    /**
     * 寻源方式
     */
    @ApiModelProperty(value = "寻源方式")
    private String sourcingMethod;

    /**
     * 采购模式
     */
    @ApiModelProperty(value = "采购模式")
    private String procurementMode;

    /**
     * 工作单类型
     */
    @ApiModelProperty(value = "工作单类型")
    private String workOrderType;

    /**
     * 受托单位名称
     */
    @ApiModelProperty(value = "受托单位名称")
    private String trusteeUnitName;

    /**
     * 委托单位名称
     */
    @ApiModelProperty(value = "委托单位名称")
    private String entrustingUnitName;

    /**
     * 地区公司
     */
    @ApiModelProperty(value = "地区公司")
    private String regionCompany;

    /**
     * 地区公司名称
     */
    @ApiModelProperty(value = "地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织
     */
    @ApiModelProperty(value = "内部组织")
    private String internalOrganization;

    /**
     * 内部组织名称
     */
    @ApiModelProperty(value = "内部组织名称")
    private String internalOrganizationName;

    /**
     * 订单创建日期
     */
    @ApiModelProperty(value = "订单创建日期")
    private LocalDateTime orderCreationDate;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String creator;

    /**
     * 订单确认日期
     */
    @ApiModelProperty(value = "订单确认日期")
    private LocalDateTime orderConfirmationDate;

    /**
     * 订单取消日期
     */
    @ApiModelProperty(value = "订单取消日期")
    private LocalDateTime orderCancellationDate;

    /**
     * 采购计划编号
     */
    @ApiModelProperty(value = "采购计划编号")
    private String procurementPlanNumber;

    /**
     * 采购计划行项目号
     */
    @ApiModelProperty(value = "采购计划行项目号")
    private String procurementPlanLineItemNumber;

    /**
     * 框架协议编号
     */
    @ApiModelProperty(value = "框架协议编号")
    private String frameworkAgreementNumber;

    /**
     * 框架协议行项目号
     */
    @ApiModelProperty(value = "框架协议行项目号")
    private String frameworkAgreementLineItemNumber;

    /**
     * 物料等级
     */
    @ApiModelProperty(value = "物料等级")
    private String materialLevel;

    /**
     * 物料分类编码
     */
    @ApiModelProperty(value = "物料分类编码")
    private String materialCategoryCode;

    /**
     * 物料分类名称
     */
    @ApiModelProperty(value = "物料分类名称")
    private String materialCategoryName;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    private String materialDescription;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String measurementUnit;

    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;

    /**
     * 接受数量
     */
    @ApiModelProperty(value = "接受数量")
    private BigDecimal acceptedQuantity;

    /**
     * 拒绝数量
     */
    @ApiModelProperty(value = "拒绝数量")
    private BigDecimal rejectedQuantity;

    /**
     * 含税单价
     */
    @ApiModelProperty(value = "含税单价")
    private BigDecimal taxIncludedUnitPrice;

    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    private BigDecimal taxRate;

    /**
     * 运费
     */
    @ApiModelProperty(value = "运费")
    private BigDecimal freight;

    /**
     * 杂费
     */
    @ApiModelProperty(value = "杂费")
    private BigDecimal miscellaneousFee;

    /**
     * 关税
     */
    @ApiModelProperty(value = "关税")
    private BigDecimal tariff;

    /**
     * 保险费
     */
    @ApiModelProperty(value = "保险费")
    private BigDecimal insuranceFee;

    /**
     * 其他费用
     */
    @ApiModelProperty(value = "其他费用")
    private BigDecimal otherFees;

    /**
     * 行项目总价
     */
    @ApiModelProperty(value = "行项目总价")
    private BigDecimal lineItemTotalPrice;

    /**
     * 制造商编码
     */
    @ApiModelProperty(value = "制造商编码")
    private String manufacturerCode;

    /**
     * 制造商名称
     */
    @ApiModelProperty(value = "制造商名称")
    private String manufacturerName;

    /**
     * 工厂
     */
    @ApiModelProperty(value = "工厂")
    private String factory;

    /**
     * 工厂名称
     */
    @ApiModelProperty(value = "工厂名称")
    private String factoryName;

    /**
     * 库存地点
     */
    @ApiModelProperty(value = "库存地点")
    private String inventoryLocation;

    /**
     * 库存地点名称
     */
    @ApiModelProperty(value = "库存地点名称")
    private String inventoryLocationName;

    /**
     * 采购结果名称
     */
    @ApiModelProperty(value = "采购结果名称")
    private String procurementResultName;

    /**
     * 草稿时间
     */
    @ApiModelProperty(value = "草稿时间")
    private LocalDateTime draftTime;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String companyCode;

    /**
     * ERP采购订单编号
     */
    @ApiModelProperty(value = "ERP采购订单编号")
    private String erpPurchaseOrderNumber;

    /**
     * 合同编号
     */
    @ApiModelProperty(value = "合同编号")
    private String contractNo;

    /**
     * ERP计划编号
     */
    @ApiModelProperty(value = "ERP计划编号")
    private String erpPlanNumber;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * ERP发送时间
     */
    @ApiModelProperty(value = "ERP发送时间")
    private LocalDateTime erpSendTime;

}
