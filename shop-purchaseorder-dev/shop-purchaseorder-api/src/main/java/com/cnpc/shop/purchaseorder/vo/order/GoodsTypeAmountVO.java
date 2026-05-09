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
public class GoodsTypeAmountVO {

    @ApiModelProperty(value = "物资分类编码")
    private String prodInfoGoodsTypeCode;

    @ApiModelProperty(value = "物资分类名称")
    private String prodInfoGoodsTypeName;

    @ApiModelProperty(value = "交易额(万)")
    private BigDecimal totalOrderAmount;
}
