package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:49
 * @description: 账款看板query
 */
@Setter
@Getter
@ToString
public class AccountsStatisticQuery {

    @NotNull(message = "开始日期不能为空！")
    @ApiModelProperty(value = "开始日期")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空！")
    @ApiModelProperty(value = "结束日期")
    private LocalDate endDate;

    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

}
