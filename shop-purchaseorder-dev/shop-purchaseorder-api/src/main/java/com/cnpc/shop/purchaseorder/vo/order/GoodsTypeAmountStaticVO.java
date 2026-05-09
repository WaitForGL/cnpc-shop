package com.cnpc.shop.purchaseorder.vo.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 物资分类交易额
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 每日各类型订单计数VO
 */
@Getter
@Setter
@ToString
public class GoodsTypeAmountStaticVO {

    @ApiModelProperty(value = "标包")
    private String standardPackage;

    @ApiModelProperty(value = "物资分类")
    private String prodInfoGoodsType;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "交易额")
    private BigDecimal totalOrderAmount;

    @ApiModelProperty(value = "占比")
    private BigDecimal proportion;
}
