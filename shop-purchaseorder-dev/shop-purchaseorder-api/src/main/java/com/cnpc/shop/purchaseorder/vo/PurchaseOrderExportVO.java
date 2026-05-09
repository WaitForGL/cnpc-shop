package com.cnpc.shop.purchaseorder.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 超时订单预警导出
 */
@Data
public class PurchaseOrderExportVO {

    @ApiModelProperty(value = "序号")
    @Excel(name = "序号")
    private Integer rowNumber;

//    @ApiModelProperty(value = "预警超时（天）")
//    @Excel(name = "预警超时（天）")
//    private Integer warningDay;

    @ApiModelProperty(value = "订单超时日期")
    @Excel(name = "订单超时日期")
    private LocalDate orderTimeoutDate;

    @ApiModelProperty(value = "采购订单编号")
    @Excel(name = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "行项目号")
    @Excel(name = "行项目号")
    private String lineItemNo;

    @ApiModelProperty(value = "供应商名称")
    @Excel(name = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "物料编码")
    @Excel(name = "物料编码")
    private String materialCode;

    @ApiModelProperty(value = "物料描述")
    @Excel(name = "物料描述")
    private String materialDescription;

    @ApiModelProperty(value = "计量单位")
    @Excel(name = "计量单位")
    private String measurementUnit;

    @ApiModelProperty(value = "数量")
    @Excel(name = "原数量")
    private Integer quantity;

    @ApiModelProperty(value = "含税单价")
    @Excel(name = "含税单价")
    private BigDecimal taxIncludedUnitPrice;

    @ApiModelProperty(value = "行项目总价")
    @Excel(name = "行项目总价")
    private BigDecimal lineItemTotalPrice;

    @ApiModelProperty(value = "订单总金额")
    @Excel(name = "订单总金额")
    private BigDecimal totalOrderAmount;

    @ApiModelProperty(value = "订单确认日期")
    @Excel(name = "订单确认日期", format = "yyyy-MM-dd")
    private LocalDateTime orderConfirmationDate;

    @ApiModelProperty(value = "地区公司名称")
    @Excel(name = "地区公司名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "内部组织名称")
    @Excel(name = "内部组织名称")
    private String internalOrganizationName;

    @ApiModelProperty(value = "创建人")
    @Excel(name = "创建人")
    private String creator;

//    @ApiModelProperty(value = "订单数据来源")
//    @Excel(name = "订单数据来源")
//    private String dataSource;

    //    @ApiModelProperty(value = "采购订单来源")
//    @Excel(name = "采购订单来源")
//    private String purchaseOrderSource;
//
//    @ApiModelProperty(value = "采购订单状态")
//    @Excel(name = "采购订单状态")
//    private String purchaseOrderStatus;
//
//    @ApiModelProperty(value = "供应商编码")
//    @Excel(name = "供应商编码")
//    private String supplierCode;
//

//
//    @ApiModelProperty(value = "是否内部供应商")
//    @Excel(name = "是否内部供应商")
//    private String isInternalSupplier;
//
//    @ApiModelProperty(value = "供应商等级")
//    @Excel(name = "供应商等级")
//    private String supplierLevel;
//
//    @ApiModelProperty(value = "供应商类型")
//    @Excel(name = "供应商类型")
//    private String supplierType;
//
//    @ApiModelProperty(value = "国内/进口")
//    @Excel(name = "国内/进口")
//    private String domesticOrImported;
//
//    @ApiModelProperty(value = "币种")
//    @Excel(name = "币种")
//    private String currency;
//

    //
//    @ApiModelProperty(value = "采购结果类型")
//    @Excel(name = "采购结果类型")
//    private String procurementResultType;
//
//    @ApiModelProperty(value = "采购结果编号")
//    @Excel(name = "采购结果编号")
//    private String procurementResultNumber;
//
//    @ApiModelProperty(value = "采购方案编号")
//    @Excel(name = "采购方案编号")
//    private String procurementSchemeNumber;
//
//    @ApiModelProperty(value = "采购方式")
//    @Excel(name = "采购方式")
//    private String procurementMethod;
//
//    @ApiModelProperty(value = "采购类别")
//    @Excel(name = "采购类别")
//    private String procurementCategory;
//
//    @ApiModelProperty(value = "采购来源")
//    @Excel(name = "采购来源")
//    private String procurementSource;
//
//    @ApiModelProperty(value = "寻源方式")
//    @Excel(name = "寻源方式")
//    private String sourcingMethod;
//
//    @ApiModelProperty(value = "采购模式")
//    @Excel(name = "采购模式")
//    private String procurementMode;
//
//    @ApiModelProperty(value = "工作单类型")
//    @Excel(name = "工作单类型")
//    private String workOrderType;
//
//    @ApiModelProperty(value = "受托单位名称")
//    @Excel(name = "受托单位名称")
//    private String trusteeUnitName;
//
//    @ApiModelProperty(value = "委托单位名称")
//    @Excel(name = "委托单位名称")
//    private String entrustingUnitName;
//
//    @ApiModelProperty(value = "地区公司")
//    @Excel(name = "地区公司")
//    private String regionCompany;
//

//
//    @ApiModelProperty(value = "内部组织")
//    @Excel(name = "内部组织")
//    private String internalOrganization;
//

//
//    @ApiModelProperty(value = "订单创建日期")
//    @Excel(name = "订单创建日期")
//    private LocalDateTime orderCreationDate;
//


//
//    @ApiModelProperty(value = "订单取消日期")
//    @Excel(name = "订单取消日期")
//    private LocalDateTime orderCancellationDate;
//
//    @ApiModelProperty(value = "采购计划编号")
//    @Excel(name = "采购计划编号")
//    private String procurementPlanNumber;
//
//    @ApiModelProperty(value = "采购计划行项目号")
//    @Excel(name = "采购计划行项目号")
//    private String procurementPlanLineItemNumber;
//
//    @ApiModelProperty(value = "框架协议编号")
//    @Excel(name = "框架协议编号")
//    private String frameworkAgreementNumber;
//
//    @ApiModelProperty(value = "框架协议行项目号")
//    @Excel(name = "框架协议行项目号")
//    private String frameworkAgreementLineItemNumber;
//
//    @ApiModelProperty(value = "物料等级")
//    @Excel(name = "物料等级")
//    private String materialLevel;
//
//    @ApiModelProperty(value = "物料分类编码")
//    @Excel(name = "物料分类编码")
//    private String materialCategoryCode;
//
//    @ApiModelProperty(value = "物料分类名称")
//    @Excel(name = "物料分类名称")
//    private String materialCategoryName;
//


//    @ApiModelProperty(value = "接受数量")
//    @Excel(name = "接受数量")
//    private BigDecimal acceptedQuantity;
//
//    @ApiModelProperty(value = "拒绝数量")
//    @Excel(name = "拒绝数量")
//    private BigDecimal rejectedQuantity;


//
//    @ApiModelProperty(value = "税率")
//    @Excel(name = "税率")
//    private BigDecimal taxRate;
//
//    @ApiModelProperty(value = "运费")
//    @Excel(name = "运费")
//    private BigDecimal freight;
//
//    @ApiModelProperty(value = "杂费")
//    @Excel(name = "杂费")
//    private BigDecimal miscellaneousFee;
//
//    @ApiModelProperty(value = "关税")
//    @Excel(name = "关税")
//    private BigDecimal tariff;
//
//    @ApiModelProperty(value = "保险费")
//    @Excel(name = "保险费")
//    private BigDecimal insuranceFee;
//
//    @ApiModelProperty(value = "其他费用")
//    @Excel(name = "其他费用")
//    private BigDecimal otherFees;
//

//
//    @ApiModelProperty(value = "制造商编码")
//    @Excel(name = "制造商编码")
//    private String manufacturerCode;
//
//    @ApiModelProperty(value = "制造商名称")
//    @Excel(name = "制造商名称")
//    private String manufacturerName;
//
//    @ApiModelProperty(value = "工厂")
//    @Excel(name = "工厂")
//    private String factory;
//
//    @ApiModelProperty(value = "工厂名称")
//    @Excel(name = "工厂名称")
//    private String factoryName;
//
//    @ApiModelProperty(value = "库存地点")
//    @Excel(name = "库存地点")
//    private String inventoryLocation;
//
//    @ApiModelProperty(value = "库存地点名称")
//    @Excel(name = "库存地点名称")
//    private String inventoryLocationName;
//
//    @ApiModelProperty(value = "采购结果名称")
//    @Excel(name = "采购结果名称")
//    private String procurementResultName;
//
//    @ApiModelProperty(value = "草稿时间")
//    @Excel(name = "草稿时间")
//    private LocalDateTime draftTime;
//
//    @ApiModelProperty(value = "公司代码")
//    @Excel(name = "ERP公司代码")
//    private String companyCode;
//
//    @ApiModelProperty(value = "ERP采购订单编号")
//    @Excel(name = "ERP采购订单编号")
//    private String erpPurchaseOrderNumber;
//
//    @ApiModelProperty(value = "合同编号")
//    @Excel(name = "合同号")
//    private String contractNo;
//
//    @ApiModelProperty(value = "ERP计划编号")
//    @Excel(name = "ERP计划编号")
//    private String erpPlanNumber;
//
//    @ApiModelProperty(value = "备注")
//    @Excel(name = "备注")
//    private String remark;
//
//    @ApiModelProperty(value = "ERP发送时间", example = "2025-02-17 13:57:35")
//    @Excel(name = "ERP发送时间")
//    private LocalDateTime erpSendTime;
//
//    @ApiModelProperty(value = "审批通过日期", example = "2025-02-17")
//    @Excel(name = "审批通过日期")
//    private LocalDate approvalPassDate;
//
//    @ApiModelProperty(value = "发货日期", example = "2025-02-17")
//    @Excel(name = "发货日期")
//    private LocalDate deliveryDate;
//
//    @ApiModelProperty(value = "收货日期", example = "2025-02-17")
//    @Excel(name = "收货日期")
//    private LocalDate receiptDate;
//
//    @ApiModelProperty(value = "结算日期", example = "2025-02-17")
//    @Excel(name = "结算日期")
//    private LocalDate settlementDate;
//
}
