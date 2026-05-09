package com.cnpc.shop.purchaseorder.vo.reconciliationorderexport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * 对账批次订单导出(争议订单)
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
public class ImportDisputedOrderExportVO {

    /**
     * 序号
     */
    @Excel(name = "序号")
    private Integer rowNumber;

    /**
     * 供应商名称
     */
    @Excel(name="供应商名称")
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
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @Excel(name="行项目号")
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
