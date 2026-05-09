package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;


@Data
public class BatchPageStatisticsVO {
    /**
     * 对账批次号
     */
    @ApiModelProperty("对账批次号")
    private String reconciliationBatchCode;

    /**
     * 应收订单商品数量
     */
    @ApiModelProperty(value = "应收订单商品数量")
    private BigDecimal receivableOrderQuantity;

    /**
     * 应收订单金额
     */
    @ApiModelProperty(value = "应收订单金额")
    private BigDecimal receivableAmount;

    /**
     * 售后订单商品数量
     */
    @ApiModelProperty(value = "售后订单商品数量")
    private BigDecimal afterSaleOrderQuantity;

    /**
     * 售后订单金额
     */
    @ApiModelProperty(value = "售后订单金额")
    private BigDecimal afterSaleAmount;

    /**
     * 争议待处理订单商品数量
     */
    @ApiModelProperty(value = "争议待处理订单商品数量")
    private BigDecimal disputePendingOrderQuantity;

    /**
     * 争议待处理订单金额
     */
    @ApiModelProperty(value = "争议待处理订单金额")
    private BigDecimal disputePendingAmount;

    /**
     * 争议待提交订单商品数量
     */
    @ApiModelProperty(value = "争议待提交订单商品数量")
    private BigDecimal disputeSubmittedOrderQuantity;

    /**
     * 争议待提交订单金额
     */
    @ApiModelProperty(value = "争议待提交订单金额")
    private BigDecimal disputeSubmittedAmount;

    /**
     * 取消订单商品数量
     */
    @ApiModelProperty(value = "取消订单商品数量")
    private BigDecimal cancelOrderQuantity;

    /**
     * 取消订单金额
     */
    @ApiModelProperty(value = "取消订单金额")
    private BigDecimal cancelAmount;
}
