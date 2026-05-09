package com.cnpc.shop.purchaseorder.query;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class OnTimeDeliveryRateStatisticsListQuery {

    /**
     * 订单确认日期-开始范围
     */
    @NotNull(message = "订单确认日期不能为空")
    @ApiModelProperty(value = "订单确认日期-开始范围")
    private LocalDate orderConfirmationDateStart;

    /**
     * 订单确认日期-结束范围
     */
    @NotNull(message = "订单确认日期不能为空")
    @ApiModelProperty(value = "订单确认日期-结束范围")
    private LocalDate orderConfirmationDateEnd;
}