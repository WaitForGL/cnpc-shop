package com.cnpc.shop.purchaseorder.vo.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 物资分类 单一 8位码交易额
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 每日各类型订单计数VO
 */
@Getter
@Setter
@ToString
public class MonthAmountVO {

    @ApiModelProperty(value = "年份")
    private Integer year;

    @ApiModelProperty(value = "月份")
    private Integer month;

    @ApiModelProperty(value = "年月")
    private String yearAndMonth;

    @ApiModelProperty(value = "当月交易额")
    private Integer currentMonthAmount;

    @ApiModelProperty(value = "累计交易额")
    private Integer cumulativeAmount;

    @ApiModelProperty(value = "环比增长率")
    private BigDecimal growthRate;
}
