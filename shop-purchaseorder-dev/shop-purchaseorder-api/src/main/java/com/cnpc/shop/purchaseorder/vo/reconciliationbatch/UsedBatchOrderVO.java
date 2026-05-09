package com.cnpc.shop.purchaseorder.vo.reconciliationbatch;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 订单使用数量
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "订单使用数量")
public class UsedBatchOrderVO {
    /**
     * 订单使用数量
     */
    @ApiModelProperty(value="订单使用数量")
    private int usedNumber;

    /**
     * 批次Id
     */
    @ApiModelProperty(value="批次Id")
    private String reconciliationBatchCode;

}
