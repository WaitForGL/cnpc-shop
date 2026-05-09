package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 每日各类型订单计数VO
 */
@Getter
@Setter
@ToString
public class OverdueCountHistoryVO {

    @ApiModelProperty(value = "日期")
    private String date;

    @ApiModelProperty(value = "计数")
    private Integer orderCount;
}
