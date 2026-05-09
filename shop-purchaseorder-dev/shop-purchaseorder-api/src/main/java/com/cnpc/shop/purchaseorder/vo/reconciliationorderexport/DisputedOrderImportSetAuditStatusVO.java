package com.cnpc.shop.purchaseorder.vo.reconciliationorderexport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 争议转应收导入
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
public class DisputedOrderImportSetAuditStatusVO implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    @ApiModelProperty(value = "行号")
    private Integer rowNum;

    /**
     * 错误信息
     */
    @ApiModelProperty(value = "错误信息")
    private String errorMsg;

    /**
     * 序号
     */
    @Excel(name = "序号")
    @ExcelProperty("序号")
    private Integer rowNumber;

    /**
     * 供应商名称
     */
    @Excel(name="供应商名称")
    @ExcelProperty("供应商名称")
    @NotBlank(message = "不能为空")
    private String supplierName;

    /**
     * 订单确认日期
     */
    @Excel(name="订单确认日期")
    @ExcelProperty("订单确认日期")
    private String orderConfirmationDate;

    /**
     * 采购订单编号
     */
    @Excel(name="采购订单编号")
    @ExcelProperty("采购订单编号")
    @NotBlank(message = "不能为空")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @Excel(name="行项目号")
    @ExcelProperty("行项目号")
    @NotBlank(message = "不能为空")
    private String lineItemNo;

    /**
     * 物料编码
     */
    @Excel(name="物料编码")
    @ExcelProperty("物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @Excel(name="物料描述")
    @ExcelProperty("物料描述")
    private String materialDescription;

    /**
     * 原数量
     */
    @Excel(name="原数量")
    @ExcelProperty("原数量")
    private String quantity;

    /**
     * 含税单价
     */
    @Excel(name="含税单价")
    @ExcelProperty("含税单价")
    private String taxIncludedUnitPrice;

    /**
     * 交易额
     */
    @Excel(name="交易额")
    @ExcelProperty("交易额")
    private String lineItemTotalPrice;

    /**
     * 待处理
     */
    @Excel(name = "待处理")
    @ExcelProperty("待处理")
    @ApiModelProperty(value="待处理")
    private String pendingQuantity;

    /**
     * 初审驳回
     */
    @Excel(name = "初审驳回")
    @ExcelProperty("初审驳回")
    @ApiModelProperty(value="初审驳回")
    private String firstRejectQuantity;

    /**
     * 复审驳回
     */
    @Excel(name = "复审驳回")
    @ExcelProperty("复审驳回")
    @ApiModelProperty(value="复审驳回")
    private String secondRejectQuantity;

    /**
     * 待提交取消
     */
    @Excel(name = "待提交")
    @ExcelProperty("待提交")
    @ApiModelProperty(value="待提交")
    private String submittedQuantity;

}
