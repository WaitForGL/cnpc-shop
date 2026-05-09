package com.cnpc.shop.purchaseorder.vo.reconciliationbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/9/5 18:05
 * @description: 对账订单提交取消合计详情VO
 */
@Setter
@Getter
@ToString
public class BatchCancelDetailVO {

    @ApiModelProperty(value = "争议数量")
    private BigDecimal disputeQuantity;

    @ApiModelProperty(value = "涉及交易额")
    private BigDecimal transactionAmount;

    @ApiModelProperty(value = "涉及交易费")
    private BigDecimal transactionFee;
}
