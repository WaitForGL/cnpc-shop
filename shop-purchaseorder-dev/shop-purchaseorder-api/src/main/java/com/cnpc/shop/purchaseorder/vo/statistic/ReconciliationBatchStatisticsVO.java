package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class ReconciliationBatchStatisticsVO {

    /**
     * 订单对账状态:1.应收订单 2.售后订单 3.争议订单 4.人工取消订单
     * 31.争议(待处理) 32.争议(待提交) 41.人工取消(待初审) 42.人工取消(待复合) 43.人工取消(已取消)
     */
    @ApiModelProperty(value = "订单对账状态:1.应收订单 2.售后订单 3.争议订单 4.人工取消订单 31.争议(待处理) 32.争议(待提交) 41.人工取消(待初审) 42.人工取消(待复合) 43.人工取消(已取消)")
    private String reconciliationStatus;

    /**
     * 商品数量
     */
    @ApiModelProperty(value = "商品数量")
    private BigDecimal number;

    /**
     * 金额
     */
    @ApiModelProperty(value = "金额")
    private BigDecimal money;

    /**
     * 交易费
     */
    @ApiModelProperty(value = "交易费")
    private BigDecimal tradingFee;
}
