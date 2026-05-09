package com.cnpc.shop.purchaseorder.vo.reconciliationorderexport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 争议订单导出
 */
@Data
public class DisputeOrderExportVO {
    /**
     * 序号
     */
    @Excel(name = "序号")
    @ApiModelProperty(value = "序号")
    private Integer number;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 地区公司
     */
    @Excel(name = "地区公司")
    @ApiModelProperty(value="地区公司")
    private String regionCompany;

    /**
     * 地区公司名称
     */
    @Excel(name = "地区公司名称")
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织
     */
    @Excel(name = "内部组织")
    @ApiModelProperty(value="内部组织")
    private String internalOrganization;

    /**
     * 内部组织名称
     */
    @Excel(name = "内部组织名称")
    @ApiModelProperty(value="内部组织名称")
    private String internalOrganizationName;

    /**
     * 订单确认日期
     */
    @Excel(name = "订单确认日期")
    @ApiModelProperty(value="订单确认日期")
    private LocalDate orderConfirmationDate;

    /**
     * 采购订单编号
     */
    @Excel(name = "采购订单编号")
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @Excel(name = "行项目号")
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 物料编码
     */
    @Excel(name = "物料编码")
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @Excel(name = "物料描述")
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 数量
     */
    @Excel(name = "原数量")
    @ApiModelProperty(value="数量")
    private BigDecimal quantity;

    /**
     * 含税单价
     */
    @Excel(name = "含税单价")
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;

    /**
     * 行项目总价
     */
    @Excel(name = "交易额")
    @ApiModelProperty(value="交易额")
    private BigDecimal lineItemTotalPrice;

//    /**
//     * 反馈结果(全部确认、全部取消、部分取消)
//     */
//    @Excel(name = "反馈结果(全部确认、全部取消、部分取消)")
//    @ApiModelProperty(value="反馈结果(全部确认、全部取消、部分取消)")
//    private String feedback;

    /**
     * 待处理
     */
    @Excel(name = "待处理")
    @ApiModelProperty(value="待处理")
    private BigDecimal pendingQuantity;

    /**
     * 初审驳回
     */
    @Excel(name = "初审驳回")
    @ApiModelProperty(value="初审驳回")
    private BigDecimal firstRejectQuantity;

    /**
     * 复审驳回
     */
    @Excel(name = "复审驳回")
    @ApiModelProperty(value="复审驳回")
    private BigDecimal secondRejectQuantity;

    /**
     * 待提交
     */
    @Excel(name = "待提交")
    @ApiModelProperty(value="待提交")
    private BigDecimal submittedQuantity;
}