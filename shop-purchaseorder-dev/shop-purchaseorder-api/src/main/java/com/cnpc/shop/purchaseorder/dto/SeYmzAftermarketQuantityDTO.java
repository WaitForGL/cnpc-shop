package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 云梦泽售后订单数量
 *
 * @author gongzhenhuan
 */
@Data
public class SeYmzAftermarketQuantityDTO {

    /**
     * 订单esId
     */
    @ApiModelProperty("订单esId")
    private String orderEsId;

    /**
     * 退回数量
     */
    @ApiModelProperty("退回数量")
    private BigDecimal returnQuantity;

}
