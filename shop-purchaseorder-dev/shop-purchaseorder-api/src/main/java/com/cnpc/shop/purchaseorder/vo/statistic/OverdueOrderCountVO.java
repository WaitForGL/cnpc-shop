package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:09
 * @description: 超时订单计数vo
 */
@Getter
@Setter
@ToString
public class OverdueOrderCountVO {

    @ApiModelProperty(value = "新增超时订单计数")
    private Integer addOverdueCount;

    @ApiModelProperty(value = "超时已发货订单计数")
    private Integer shippedOverdueCount;

    @ApiModelProperty(value = "待跟进超时订单计数")
    private Integer followOverdueCount;


}
