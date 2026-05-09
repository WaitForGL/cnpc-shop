package com.cnpc.shop.purchaseorder.query.accountsddashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

/**
 * @author liu2Yuan
 * @date 2025/9/18 14:11
 * @description: 订单统计看板查询条件
 */
@Getter
@Setter
@ToString
public class OrderDashboardQuery {

    @ApiModelProperty(value = "采购订单状态")
    private String purchaseOrderStatus;

    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @ApiModelProperty(value = "订单创建日期-开始范围")
    private LocalDate orderCreationDateStart;

    @ApiModelProperty(value = "订单创建日期-结束范围")
    private LocalDate orderCreationDateEnd;

    @ApiModelProperty(value = "订单确认日期-开始范围")
    private LocalDate orderConfirmationDateStart;

    @ApiModelProperty(value = "订单确认日期-结束范围")
    private LocalDate orderConfirmationDateEnd;

    @ApiModelProperty(value = "订单取消日期-开始范围")
    private LocalDate orderCancellationDateStart;

    @ApiModelProperty(value = "订单取消日期-结束范围")
    private LocalDate orderCancellationDateEnd;

}
