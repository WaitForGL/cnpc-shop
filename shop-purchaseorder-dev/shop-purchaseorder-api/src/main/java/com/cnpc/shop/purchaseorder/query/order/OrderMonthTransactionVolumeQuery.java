package com.cnpc.shop.purchaseorder.query.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

/**
 * @author lxt
 * @date 2025/7/23 15:49
 * @description: 订单看板query
 */
@Setter
@Getter
@ToString
public class OrderMonthTransactionVolumeQuery {
    @ApiModelProperty(value = "供应商名称")
    private String supplierNames;

    @ApiModelProperty(value = "供应商编码")
    private List<String> supplierCodes;

    @ApiModelProperty(value = "采购订单状态集合")
    private List<String> purchaseOrderStatuses;

    @ApiModelProperty(value = "订单创建日期-开始范围")
    private LocalDate orderCreationDateStart;

    @ApiModelProperty(value = "订单创建日期-结束范围")
    private LocalDate orderCreationDateEnd;

    @ApiModelProperty(value = "订单确认日期-开始范围")
    private LocalDate orderConfirmationDateStart;

    @ApiModelProperty(value = "订单确认日期-结束范围")
    private LocalDate orderConfirmationDateEnd;

    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "地区公司code")
    private List<String> regionCompanyCodeList;
}
