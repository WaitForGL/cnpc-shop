package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 *
 * @author gongzhenhuan
 */
@Data
public class AfterSalesOrderQueryDTO {

    /**
     * 售后单编号
     */
    @ApiModelProperty(value="售后单编号")
    private String salesOrderNumber;


    /**
     * 售后单类型：1.退货，2.换货
     */
    @ApiModelProperty(value="售后单类型：1.退货，2.换货")
    private String type;

    /**
     * 售后开始时间
     */
    @ApiModelProperty(value="售后开始时间")
    private LocalDateTime afterSalesStartTime;

    /**
     * 售后结束时间
     */
    @ApiModelProperty(value="售后结束时间")
    private LocalDateTime afterSalesEndTime;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 数据(订单)来源
     */
    @ApiModelProperty(value="数据(订单)来源")
    private String dataSource;
}
