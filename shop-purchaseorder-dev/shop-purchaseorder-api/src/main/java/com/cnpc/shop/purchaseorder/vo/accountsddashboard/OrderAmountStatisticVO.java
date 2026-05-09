package com.cnpc.shop.purchaseorder.vo.accountsddashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/9/18 9:57
 * @description: 已确认订单金额统计
 */
@Getter
@Setter
@ToString
public class OrderAmountStatisticVO {

    @ApiModelProperty(value = "电商名称")
    private String supplierName;

    @ApiModelProperty(value = "电商编码")
    private String supplierCode;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "订单计数")
    private Integer orderCount;

}
