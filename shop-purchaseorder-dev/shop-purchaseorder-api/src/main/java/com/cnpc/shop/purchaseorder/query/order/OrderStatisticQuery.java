package com.cnpc.shop.purchaseorder.query.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author lxt
 * @date 2025/7/23 15:49
 * @description: 订单看板query
 */
@Setter
@Getter
@ToString
public class OrderStatisticQuery {

    @ApiModelProperty(value = "订单创建开始日期")
    private String orderCreationDateStart;

    @ApiModelProperty(value = "订单创建结束日期")
    private String orderCreationDateEnd;

    @ApiModelProperty(value = "订单确认日期-开始范围")
    private String orderConfirmationDateStart;

    @ApiModelProperty(value = "订单确认日期-结束范围")
    private String orderConfirmationDateEnd;

//    @ApiModelProperty(value = "供应商名称")
//    private List<String> supplierNames;

    @ApiModelProperty(value = "供应商编码")
    private List<String> supplierCodes;

    @ApiModelProperty(value = "采购订单状态集合")
    private List<String> purchaseOrderStatuses;
}
