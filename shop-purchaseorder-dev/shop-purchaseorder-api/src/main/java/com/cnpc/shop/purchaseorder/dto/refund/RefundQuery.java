package com.cnpc.shop.purchaseorder.dto.refund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@ApiModel(value = "退款单查询")
public class RefundQuery {

    /**
     * 退款单编码
     */
    @ApiModelProperty(value = "退款单编码")
    private String refundCode;

    /**
     * 退款单名称
     */
    @ApiModelProperty(value = "退款单名称")
    private String refundName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value = "供应商编码")
    private Long supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
}
