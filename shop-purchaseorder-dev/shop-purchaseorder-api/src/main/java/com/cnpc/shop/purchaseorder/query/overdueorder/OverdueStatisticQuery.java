package com.cnpc.shop.purchaseorder.query.overdueorder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/7/23 15:49
 * @description: 超时订单看板query
 */
@Setter
@Getter
@ToString
public class OverdueStatisticQuery {

    @ApiModelProperty(value = "开始日期")
    private String startDate;

    @ApiModelProperty(value = "结束日期")
    private String endDate;

    @ApiModelProperty(value = "采购商名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "供应商名称，逗号拼接")
    private String supplierName;

    @ApiModelProperty(value = "供应商编码，逗号拼接")
    private String supplierCode;
}
