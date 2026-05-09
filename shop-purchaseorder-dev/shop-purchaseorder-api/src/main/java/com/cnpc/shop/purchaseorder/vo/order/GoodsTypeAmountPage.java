package com.cnpc.shop.purchaseorder.vo.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物资分类 单一 8位码交易额
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 每日各类型订单计数VO
 */
@Getter
@Setter
@ToString
public class GoodsTypeAmountPage {

    @ApiModelProperty(value = "数据集")
    private List<GoodsTypeAmountVO> records;

    @ApiModelProperty(value = "总交易额(万)")
    private BigDecimal totalOrderAmount;

    @ApiModelProperty(value = "总数")
    protected long total = 0;

    @ApiModelProperty(value = "页数据量")
    protected long size = 10;

    @ApiModelProperty(value = "页码")
    protected long current = 1;

}
