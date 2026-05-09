package com.cnpc.shop.purchaseorder.vo.accounts;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author liu2Yuan
 * @date 2025/7/23 16:16
 * @description: 账单金额历史趋势计数VO
 */
@Getter
@Setter
@ToString
public class AccountsHistoryVO {

    @ApiModelProperty(value = "日期")
    private String date;

    @ApiModelProperty(value = "金额")
    private BigDecimal amount;
}
