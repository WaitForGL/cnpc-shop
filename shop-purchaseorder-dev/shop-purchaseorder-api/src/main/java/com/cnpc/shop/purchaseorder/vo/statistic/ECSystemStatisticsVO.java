package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 电商系统统计
 */
@Data
public class ECSystemStatisticsVO {

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "值")
    private Long value;
}
