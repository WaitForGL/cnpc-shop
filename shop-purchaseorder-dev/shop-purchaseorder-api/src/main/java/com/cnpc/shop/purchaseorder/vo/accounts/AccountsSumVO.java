package com.cnpc.shop.purchaseorder.vo.accounts;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/8/6 9:41
 * @description: 账款金额统计VO
 */
@Getter
@Setter
@ToString
public class AccountsSumVO {

    @ApiModelProperty(value = "退款单金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "对账批次应收金额")
    private BigDecimal reconciliationBatchAmount;

    @ApiModelProperty(value = "结算单金额")
    private BigDecimal settlementAmount;

    @ApiModelProperty(value = "回款单金额")
    private BigDecimal retrieveAmount;

    @ApiModelProperty(value = "开票金额")
    private BigDecimal invoiceAmount;

    @ApiModelProperty(value = "挂帐金额")
    private BigDecimal onAcAmountAmount;

    @ApiModelProperty(value = "取消金额")
    private BigDecimal cancelAmount;
}
