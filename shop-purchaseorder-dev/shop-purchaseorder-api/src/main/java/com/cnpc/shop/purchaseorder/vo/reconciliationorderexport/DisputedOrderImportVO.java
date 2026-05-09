package com.cnpc.shop.purchaseorder.vo.reconciliationorderexport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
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
public class DisputedOrderImportVO implements IExcelDataModel, IExcelModel {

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
    private Integer rowNumber;

    /**
     * 供应商名称
     */
    @Excel(name="供应商名称")
    @NotBlank(message = "不能为空")
    private String supplierName;

    /**
     * 订单确认日期
     */
    @Excel(name="订单确认日期")
    private String orderConfirmationDate;

    /**
     * 采购订单编号
     */
    @Excel(name="采购订单编号")
    @NotBlank(message = "不能为空")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @Excel(name="行项目号")
    @NotBlank(message = "不能为空")
    private String lineItemNo;

    /**
     * 物料编码
     */
    @Excel(name="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @Excel(name="物料描述")
    private String materialDescription;

    /**
     * 原数量
     */
    @Excel(name="原数量")
    private String quantity;

    /**
     * 含税单价
     */
    @Excel(name="含税单价")
    private String taxIncludedUnitPrice;

    /**
     * 交易额
     */
    @Excel(name="交易额")
    private String lineItemTotalPrice;

    /**
     * 争议数量
     */
    @Excel(name="争议数量")
    private String disputeQuantity;

    /**
     * 转入应收数量
     */
    @Excel(name="转入应收数量")
    private String transferredReceivableQuantity;

    /**
     * 剩余争议数量
     */
    @Excel(name="剩余争议数量")
    private String remainingDisputeQuantity;

    /**
     * 备注
     */
    @Excel(name="备注")
    private String remark;

}
