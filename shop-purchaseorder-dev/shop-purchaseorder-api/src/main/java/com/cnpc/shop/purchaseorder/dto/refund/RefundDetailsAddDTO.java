package com.cnpc.shop.purchaseorder.dto.refund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 退款单明细
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@ApiModel(value = "退款单明细")
public class RefundDetailsAddDTO {

    /**
     * 订单Id
     */
    @ApiModelProperty(value="订单Id")
    @NotNull(message = "订单Id不能为空")
    private Long purchaseOrderId;

    /**
     * 采购订单编号
     */
    @ApiModelProperty(value="采购订单编号")
    @NotBlank(message = "采购订单编号不能为空")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    @NotBlank(message = "行项目号不能为空")
    private String lineItemNo;

    /**
     * 物料描述
     */
    @ApiModelProperty(value="物料描述")
    @NotBlank(message = "物料描述不能为空")
    private String materialDescription;

    /**
     * 退货数量
     */
    @ApiModelProperty(value="退货数量")
    @NotNull(message = "退货数量不能为空")
    private BigDecimal refundNum;

    /**
     * 退款金额
     */
    @ApiModelProperty(value="退款金额")
    @NotNull(message = "退款金额不能为空")
    private BigDecimal refundAmount;

    /**
     * 含税单价
     */
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;

}
