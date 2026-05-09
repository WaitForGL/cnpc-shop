package com.cnpc.shop.purchaseorder.vo.ymzAftermarket;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 云梦泽售后信息数据
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
public class YmzAfterStatisticsVO {

    /**
     * 售后单数量
     */
    @ApiModelProperty(value="售后单数量")
    private Integer count;

    /**
     * 售后单交易额
     */
    @ApiModelProperty(value="售后单交易额")
    private String transactionAmount;
}