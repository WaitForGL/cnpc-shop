package com.cnpc.shop.standardcommodity.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSupplierBiddingExcel {
    /**
     * 批次名称
     */
    @Excel(name = "批次名称")
    private String batchName;

    /**
     * 品名编码
     */
    @Excel(name = "品名编码")
    private String mdmCatCode;

    /**
     * 品名名称
     */
    @Excel(name = "品名名称")
    private String mdmCatName;

    /**
     * 8位码商品sku(物料编码)
     */
    @Excel(name = "物料编码")
    private String mdmSku;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    private String prodInfoName;
    /**
     * 基准价
     */
    @Excel(name = "基准价")
    private BigDecimal standardPrice;

    /**
     * 竞价价格
     */
    @Excel(name = "竞价价格")
    private BigDecimal biddingPrice;
    /**
     * 供应商
     */
    @Excel(name = "供应商")
    private String supplier;

    /**
     * 竞价状态
     */
    @Excel(name = "竞价状态")
    private String biddingState;

    /**
     * 审批状态
     */
    @Excel(name = "审批状态")
    private String approvalState;
}