package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/9/19 15:32
 * @description: 按照采购单位（局级）交易额汇总
 */
@Getter
@Setter
@ToString
public class OrderUserAmountSummary {

    @ApiModelProperty(value = "汇总描述")
    private String summaryDesc;

    @ApiModelProperty(value = "结果列表")
    private List<OrderUserCountVO> orderUserCountList;
}
