package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PurchaseOrderListQuery {

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    /**
     * 订单创建日期-开始范围
     */
    @ApiModelProperty(value = "订单创建日期-开始范围")
    private String orderCreationDateStart;

    /**
     * 订单创建日期-结束范围
     */
    @ApiModelProperty(value = "订单创建日期-结束范围")
    private String orderCreationDateEnd;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String creator;
}
