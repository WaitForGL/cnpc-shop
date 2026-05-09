package com.cnpc.shop.purchaseorder.query.overdueeditlog;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/6/17 10:58
 * @description: 超时订单统计查询条件
 */
@Getter
@Setter
@ToString
public class OverduePurchaseEditLogQuery {

    @ApiModelProperty(value = "订单在Es中的主键")
    private String orderEsId;
}
