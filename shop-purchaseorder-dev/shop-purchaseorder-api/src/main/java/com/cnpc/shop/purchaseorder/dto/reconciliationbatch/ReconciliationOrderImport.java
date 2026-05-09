package com.cnpc.shop.purchaseorder.dto.reconciliationbatch;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025-4-18 15:45:47
 */
@Setter
@Getter
@ToString
@ColumnWidth(30)
public class ReconciliationOrderImport {

    @ExcelProperty(value =  "序号")
    private Integer sort;

    /**
     * 错误信息
     */
    private String errorMsg;

    @ExcelProperty(value =  "采购订单编号")
    @NotBlank(message = "采购订单编号不能为空！")
    private String purchaseOrderNo;

    @ExcelProperty(value =  "行项目号")
    @NotBlank(message = "行项目号不能为空！")
    @ColumnWidth(20)
    private String lineItemNo;

    @ExcelProperty(value =  "采购订单状态")
    private String purchaseOrderStatus;

    @ExcelProperty(value =  "供应商名称")
    private String supplierName;

    @ExcelProperty(value =  "物料编码")
    private String materialCode;

    @ExcelProperty(value =  "物料描述")
    private String materialDescription;

    @ExcelProperty(value =  "计量单位")
    private String measurementUnit;

    @ExcelProperty(value =  "数量")
    private BigDecimal quantity;

    @ExcelProperty(value =  "含税单价")
    private BigDecimal taxIncludedUnitPrice;

    @ExcelProperty(value =  "税率")
    private BigDecimal taxRate;

    @ExcelProperty(value =  "行项目总价")
    private BigDecimal lineItemTotalPrice;

    @ExcelProperty(value =  "订单总金额")
    private BigDecimal totalOrderAmount;

    @ExcelProperty(value =  "订单确认日期")
    private String orderConfirmationDate;

    @ExcelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ExcelProperty(value = "内部组织名称")
    private String internalOrganizationName;

    @ExcelProperty(value = "创建人")
    private String creator;

    @ExcelProperty(value = "对账批次code")
    private String reconciliationBatchCode;

    @ExcelProperty(value = "订单对账状态")
    private String reconciliationStatus;
}
