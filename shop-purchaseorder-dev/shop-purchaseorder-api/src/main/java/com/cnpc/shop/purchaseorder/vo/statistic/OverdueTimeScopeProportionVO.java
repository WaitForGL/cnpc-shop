package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 超时天数在所有超时订单中的占比
 */
@Getter
@Setter
@ToString
public class OverdueTimeScopeProportionVO {

    @ApiModelProperty(value = "键值")
    private String key;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "计数")
    private Integer orderCount;

    @ApiModelProperty(value = "百分比")
    private BigDecimal percentage;
}
