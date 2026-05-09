package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Created by liu2yuan
 * @description  指标导入结果
 * @date Created in 2023/8/1 9:51
 * @modified by ***
 */
@Setter
@Getter
public class SereconciliationOrderResult {
    /**
     * 成功记录数
     */
    @ApiModelProperty(value = "成功记录数")
    private Integer successSize;

    /**
     * 失败记录数
     */
    @ApiModelProperty(value = "失败记录数")
    private Integer failSize;

    /**
     * 重复记录数
     */
    @ApiModelProperty(value = "重复记录数")
    private Integer repetitionSize;

    /**
     * 失败信息
     */
    private String errorMsg;

    /**
     * 导入批次编码
     */
    @ApiModelProperty(value = "导入批次编码")
    private String importBatchCode;

    /**
     * 成功集合
     */
    @ApiModelProperty(value = "成功记录")
    private List<SeReconciliationOrderImportVO> successList;

    /**
     * 失败集合
     */
    @ApiModelProperty(value = "失败记录")
    private List<SeReconciliationOrderImportVO> errorList;

    /**
     * 商品数量
     */
    @ApiModelProperty(value = "商品数量")
    private BigDecimal quantity;

    /**
     * 应收条数
     */
    @ApiModelProperty(value = "应收条数")
    private Integer receivableSize;

    /**
     * 应收商品数量
     */
    @ApiModelProperty(value = "应收商品数量")
    private BigDecimal receivableQuantity;

    /**
     * 应收金额
     */
    @ApiModelProperty(value = "应收金额")
    private BigDecimal receivableAmount;

    /**
     * 争议条数
     */
    @ApiModelProperty(value = "争议条数")
    private Integer disputedSize;

    /**
     * 争议商品数量
     */
    @ApiModelProperty(value = "争议商品数量")
    private BigDecimal disputedQuantity;

    /**
     * 争议金额
     */
    @ApiModelProperty(value = "争议金额")
    private BigDecimal disputedAmount;

    /**
     * 售后条数
     */
    @ApiModelProperty(value = "售后条数")
    private Integer afterSaleSize;

    /**
     * 售后条数
     */
    @ApiModelProperty(value = "售后数量")
    private BigDecimal afterSaleQuantity;

    /**
     * 售后金额
     */
    @ApiModelProperty(value = "售后金额")
    private BigDecimal afterSaleAmount;

    /**
     * 导入失败数量
     */
    @ApiModelProperty(value = "导入失败数量")
    private BigDecimal importFailedQuantity;

    /**
     * 导入失败金额
     */
    @ApiModelProperty(value = "导入失败金额")
    private BigDecimal importFailedAmount;
}
