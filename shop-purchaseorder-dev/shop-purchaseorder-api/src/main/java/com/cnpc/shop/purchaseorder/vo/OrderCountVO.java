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
public class OrderCountVO {

    @ApiModelProperty(value = "对账批次号")
    private String reconciliationBatchCode;

    @ApiModelProperty(value = "审核中数量")
    private Integer auditNumber;
}
