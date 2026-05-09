package com.cnpc.shop.purchaseorder.vo.accounts;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/8/6 9:41
 * @description: 账款单统计VO
 */
@Getter
@Setter
@ToString
public class AccountsCountVO {

    @ApiModelProperty(value = "对账批次数量")
    private Integer reconciliationBatchCount;

    @ApiModelProperty(value = "结算单数量")
    private Integer settlementCount;

    @ApiModelProperty(value = "回款单数量")
    private Integer retrieveCount;

    @ApiModelProperty(value = "开票数量")
    private Integer invoiceCount;

    @ApiModelProperty(value = "挂帐数量")
    private Integer onAccountCount;

    @ApiModelProperty(value = "取消数量")
    private Integer cancelCount;
}
