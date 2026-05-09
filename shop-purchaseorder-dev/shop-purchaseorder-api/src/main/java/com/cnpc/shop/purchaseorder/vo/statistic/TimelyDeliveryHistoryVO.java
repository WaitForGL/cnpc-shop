package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/7/25 10:53
 * @description: 到货及时率同比环比VO
 */
@Setter
@Getter
@ToString
public class TimelyDeliveryHistoryVO {

    @ApiModelProperty(value = "年份")
    private Integer year;

    @ApiModelProperty(value = "月份")
    private Integer month;

    @ApiModelProperty(value = "季度")
    private Integer quarter;

    @ApiModelProperty(value = "时间段")
    private String timeSlot;

    @ApiModelProperty(value = "订单计数")
    private Integer count;

    @ApiModelProperty(value = "超时订单计数")
    private Integer overdueCount;

    @ApiModelProperty(value = "到货及时率")
    private BigDecimal deliveryRate;

    @ApiModelProperty(value = "同比值")
    private BigDecimal yoyValue;

    @ApiModelProperty(value = "环比值")
    private BigDecimal qoqValue;
}
