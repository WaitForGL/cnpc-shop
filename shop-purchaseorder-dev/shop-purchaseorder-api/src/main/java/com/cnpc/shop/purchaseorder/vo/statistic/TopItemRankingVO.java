package com.cnpc.shop.purchaseorder.vo.statistic;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:29
 * @description: TOP商品排序VO
 */
@Getter
@Setter
@ToString
public class TopItemRankingVO {

    @ApiModelProperty(value = "x序号")
    private Integer sort;

    @ApiModelProperty(value = "物料描述")
    private String materialDescription;

    @ApiModelProperty(value = "计数")
    private Integer count;
}
