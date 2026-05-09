package com.cnpc.shop.purchaseorder.dto.orderimport;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2025-4-18 15:45:47
 */
@Setter
@Getter
@ToString
@ColumnWidth(30)
public class PurchaseOrderImport {

    @ExcelProperty(value = "序号")
    private Integer sort;

    @ExcelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ExcelProperty(value = "行项目号")
    private String lineItemNo;

    @ExcelIgnore
    @ApiModelProperty(value = "订单数据来源")
    private String dataSource;

    @ExcelProperty(value = "采购订单来源")
    private String purchaseOrderSource;

    @ExcelProperty(value = "采购订单状态")
    private String purchaseOrderStatus;

    @ExcelProperty(value = "供应商编码")
    private String supplierCode;

    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    @ExcelProperty(value = "第三方商品编码")
    private String supplierSku;

    @ExcelProperty(value = "是否内部供应商")
    private String isInternalSupplier;

    @ExcelProperty(value = "供应商等级")
    private String supplierLevel;

    @ExcelProperty(value = "供应商类型")
    private String supplierType;

    @ExcelProperty(value = "国内/进口")
    private String domesticOrImported;

    @ExcelProperty(value = "币种")
    private String currency;

    @ExcelProperty(value = "订单总金额")
    private BigDecimal totalOrderAmount;

    @ExcelProperty(value = "采购结果类型")
    private String procurementResultType;

    @ExcelProperty(value = "采购结果编号")
    private String procurementResultNumber;

    @ExcelProperty(value = "采购方案编号")
    private String procurementSchemeNumber;

    @ExcelProperty(value = "采购方式")
    private String procurementMethod;

    @ExcelProperty(value = "采购类别")
    private String procurementCategory;

    @ExcelProperty(value = "采购来源")
    private String procurementSource;

    @ExcelProperty(value = "寻源方式")
    private String sourcingMethod;

    @ExcelProperty(value = "采购模式")
    private String procurementMode;

    @ExcelProperty(value = "工作单类型")
    private String workOrderType;

    @ExcelProperty(value = "受托单位名称")
    private String trusteeUnitName;

    @ExcelProperty(value = "委托单位名称")
    private String entrustingUnitName;

    @ExcelProperty(value = "地区公司")
    private String regionCompany;

    @ExcelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ExcelProperty(value = "内部组织")
    private String internalOrganization;

    @ExcelProperty(value = "内部组织名称")
    private String internalOrganizationName;

    @ExcelProperty(value = "订单创建日期")
    private LocalDateTime orderCreationDate;

    @ExcelProperty(value = "创建人")
    private String creator;

    @ExcelProperty(value = "订单确认日期")
    private LocalDateTime orderConfirmationDate;

    @ExcelProperty(value = "订单取消日期")
    private LocalDateTime orderCancellationDate;

    @ExcelProperty(value = "采购计划编号")
    private String procurementPlanNumber;

    @ExcelProperty(value = "采购计划行项目号")
    private String procurementPlanLineItemNumber;

    @ExcelProperty(value = "框架协议编号")
    private String frameworkAgreementNumber;

    @ExcelProperty(value = "框架协议行项目号")
    private String frameworkAgreementLineItemNumber;

    @ExcelProperty(value = "物料等级")
    private String materialLevel;

    @ExcelProperty(value = "物料分类编码")
    private String materialCategoryCode;

    @ExcelProperty(value = "物料分类名称")
    private String materialCategoryName;

    @ExcelProperty(value = "物料编码")
    private String materialCode;

    @ExcelProperty(value = "物料描述")
    private String materialDescription;

    @ExcelProperty(value = "计量单位")
    private String measurementUnit;

    @ExcelProperty(value = "数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal quantity;

    @ExcelProperty(value = "接受数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal acceptedQuantity;

    @ExcelProperty(value = "拒绝数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal rejectedQuantity;

    @ExcelProperty(value = "含税单价")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal taxIncludedUnitPrice;

    @ExcelProperty(value = "税率")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal taxRate;

    @ExcelProperty(value = "运费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal freight;

    @ExcelProperty(value = "杂费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal miscellaneousFee;

    @ExcelProperty(value = "关税")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal tariff;

    @ExcelProperty(value = "保险费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal insuranceFee;

    @ExcelProperty(value = "其他费用")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal otherFees;

    @ExcelProperty(value = "行项目总价")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal lineItemTotalPrice;

    @ExcelProperty(value = "制造商编码")
    private String manufacturerCode;

    @ExcelProperty(value = "制造商名称")
    private String manufacturerName;

    @ExcelProperty(value = "工厂")
    private String factory;

    @ExcelProperty(value = "工厂名称")
    private String factoryName;

    @ExcelProperty(value = "库存地点")
    private String inventoryLocation;

    @ExcelProperty(value = "库存地点名称")
    private String inventoryLocationName;

    @ExcelProperty(value = "采购结果名称")
    private String procurementResultName;

    @ExcelProperty(value = "草稿时间")
    private LocalDateTime draftTime;

    @ExcelProperty(value = "公司代码")
    private String companyCode;

    @ExcelProperty(value = "ERP采购订单编号")
    private String erpPurchaseOrderNumber;

    @ExcelProperty(value = "合同编号")
    private String contractNo;

    @ExcelProperty(value = "ERP计划编号")
    private String erpPlanNumber;

    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelProperty(value = "ERP发送时间")
    private LocalDateTime erpSendTime;

    @ExcelProperty(value = "发货日期")
    private String deliveryDate;

    @ExcelProperty(value = "收货日期")
    private String receiptDate;

    @ExcelProperty(value = "结算日期")
    private String settlementDate;
}
