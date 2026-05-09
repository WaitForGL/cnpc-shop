package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单关联订单信息
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单关联订单信息")
public class SettlementOrderVO {


    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierEmail;

    /**
     * 订单确认日期
     */
    @ApiModelProperty(value="订单确认日期")
    private LocalDateTime orderConfirmationDate;

    /**
     * 物料编码
     */
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 计量单位
     */
    @ApiModelProperty(value="计量单位")
    private String measurementUnit;

    /**
     * 结算数量
     */
    @ApiModelProperty(value="结算数量")
    private BigDecimal settleNum;

    /**
     * 含税单价
     */
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;

    /**
     * 结算金额
     */
    @ApiModelProperty(value="结算金额")
    private BigDecimal settleMoney;

    /**
     * es中所用的主键
     */
    @ApiModelProperty(value="es中所用的主键")
    private String orderEsId;

    /**
     * 未售后货物数量
     */
    @ApiModelProperty(value="未售后货物数量")
    private BigDecimal unRefundQuantity;

    /**
     * 订单Id
     */
    @ApiModelProperty(value="订单Id")
    private Long purchaseOrderId;
}
