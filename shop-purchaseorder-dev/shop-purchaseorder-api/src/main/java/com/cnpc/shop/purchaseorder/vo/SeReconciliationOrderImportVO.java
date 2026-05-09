package com.cnpc.shop.purchaseorder.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;

/**
 * 对账批次订单表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Setter
@Getter
@ToString
public class SeReconciliationOrderImportVO implements IExcelDataModel, IExcelModel {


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
     * 反馈结果
     */
    @Excel(name="反馈结果(全部确认、部分取消、全部取消)")
    @ExcelProperty("反馈结果(全部确认、部分取消、全部取消)")
    @NotBlank(message = "不能为空")
    private String feedbackResult;

    /**
     * 已确认数量
     */
    @Excel(name="已确认数量")
    @ExcelProperty("已确认数量")
    private String confirmedQuantity;

    /**
     * 取消数量
     */
    @Excel(name="取消数量")
    @ExcelProperty("取消数量")
    private String cancelledQuantity;

    /**
     * 备注
     */
    @Excel(name="备注")
    @ExcelProperty("备注")
    private String remark;

}
