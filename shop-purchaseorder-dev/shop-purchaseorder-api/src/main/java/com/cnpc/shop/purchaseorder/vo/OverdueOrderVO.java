package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 超时订单统计
 */
@Getter
@Setter
@ToString
public class OverdueOrderVO {

    @ApiModelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "超时订单数量")
    private Integer orderCount;

    @ApiModelProperty(value = "超时订单金额（万）")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "超时供应商数量")
    private Integer supplierCount;
}
