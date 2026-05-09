package com.cnpc.shop.purchaseorder.query;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @author LXT
 */
@Data
public class CommodityTransactionVolumeQuery {
    /**
     * 订单确认日期-开始范围
     */
    @ApiModelProperty(value = "订单确认日期-开始范围")
    private LocalDate orderConfirmationDateStart;
    /**
     * 订单确认日期-结束范围
     */
    @ApiModelProperty(value = "订单确认日期-结束范围")
    private LocalDate orderConfirmationDateEnd;
    /**
     * 采购订单状态集合
     */
    @ApiModelProperty(value = "采购订单状态集合")
    private List<String> purchaseOrderStatuses;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    /**
     * 物资描述
     */
    @ApiModelProperty(value = "物资描述")
    private String materialDescription;
}