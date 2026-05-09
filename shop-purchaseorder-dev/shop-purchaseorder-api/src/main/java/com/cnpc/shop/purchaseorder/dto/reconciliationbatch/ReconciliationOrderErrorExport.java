package com.cnpc.shop.purchaseorder.dto.reconciliationbatch;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.BorderStyleEnum;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.alibaba.excel.enums.poi.VerticalAlignmentEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2025-4-18 15:45:47
 */
@Setter
@Getter
@ToString
@ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER,verticalAlignment = VerticalAlignmentEnum.CENTER,
        borderLeft = BorderStyleEnum.THIN,borderRight = BorderStyleEnum.THIN,borderTop = BorderStyleEnum.THIN,borderBottom = BorderStyleEnum.THIN )
public class ReconciliationOrderErrorExport {

    @ExcelProperty(value =  "序号")
    private Integer sort;

    @ExcelProperty(value = "错误信息")
    @ColumnWidth(40)
    private String errorMsg;

    @ExcelProperty(value = "采购订单编号")
    @ColumnWidth(20)
    private String purchaseOrderNo;

    @ExcelProperty(value = "行项目号")
    @ColumnWidth(20)
    private String lineItemNo;

    @ExcelProperty(value = "采购订单状态")
    @ColumnWidth(20)
    private String purchaseOrderStatus;

    @ExcelProperty(value = "供应商名称")
    @ColumnWidth(28)
    private String supplierName;

    @ExcelProperty(value = "物料编码")
    @ColumnWidth(20)
    private String materialCode;

    @ExcelProperty(value = "物料描述")
    @ColumnWidth(70)
    private String materialDescription;

    @ExcelProperty(value = "计量单位")
    @ColumnWidth(12)
    private String measurementUnit;

    @ExcelProperty(value = "数量")
    private BigDecimal quantity;

    @ExcelProperty(value = "含税单价")
    @ColumnWidth(12)
    private BigDecimal taxIncludedUnitPrice;

    @ExcelProperty(value = "税率")
    private BigDecimal taxRate;

    @ExcelProperty(value = "行项目总价")
    @ColumnWidth(15)
    private BigDecimal lineItemTotalPrice;

    @ExcelProperty(value = "订单总金额")
    @ColumnWidth(15)
    private BigDecimal totalOrderAmount;

    @ExcelProperty(value = "订单确认日期")
    @ColumnWidth(20)
    private LocalDateTime orderConfirmationDate;

    @ExcelProperty(value = "地区公司名称")
    @ColumnWidth(30)
    private String regionCompanyName;

    @ExcelProperty(value = "内部组织名称")
    @ColumnWidth(30)
    private String internalOrganizationName;

    @ExcelProperty(value = "创建人")
    @ColumnWidth(12)
    private String creator;

    @ExcelProperty(value = "对账批次code")
    @ColumnWidth(20)
    private String reconciliationBatchCode;

    @ExcelProperty(value = "订单对账状态")
    @ColumnWidth(20)
    private String reconciliationStatus;
//
//    @ExcelProperty(value = "发现超时时间")
//    @ColumnWidth(20)
//    private String orderTimeoutDateStr;
//
//    @ExcelProperty(value = "超时天数")
//    @ColumnWidth(15)
//    private Integer overdueDays;
//
//    @ExcelProperty(value = "超时原因")
//    @ColumnWidth(15)
//    private String timeoutReason;
//
//    @ExcelProperty(value = "预计发货时间")
//    @ColumnWidth(20)
//    private String expectDeliveryTimeStr;
//
//    @ExcelProperty(value = "备注")
//    private String reasonRemark;
}
