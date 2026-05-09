package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/19 15:40
 * @description: 超时订单统计VO
 */
@Getter
@Setter
@ToString
public class OverdueStatisticVO {

    @ApiModelProperty(value = "统计列表")
    private List<OverdueOrderVO> overdueOrders;

    @ApiModelProperty(value = "超时订单数量")
    private Integer orderCount;

    @ApiModelProperty(value = "超时订单金额合计（万元）")
    private BigDecimal overdueAmountSum;

    @ApiModelProperty(value = "超时供应商数量")
    private Integer supplierCount;
}
