package com.cnpc.shop.purchaseorder.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OnTimeDeliveryRateStatisticsListDTO {
    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 年
     */
    @ApiModelProperty(value="年")
    private Integer year;

    /**
     * 季度
     */
    @ApiModelProperty(value="季度")
    private Integer quarter;

    /**
     * 月
     */
    @ApiModelProperty(value="月")
    private Integer month;

    /**
     * 超过10天未到货的订单数量
     */
    @ApiModelProperty(value="超过10天未到货的订单数量")
    private Integer unreceivedQuantity = 0;

    /**
     * 到货超过10天的订单数量
     */
    @ApiModelProperty(value="到货超过10天的订单数量")
    private Integer excessiveDeliveryTimeQuantity = 0;

    /**
     * 超时订单数量
     */
    @ApiModelProperty(value = "超时订单数量")
    private Integer overdueOrderQuantity = 0;

    /**
     * 上一维度超时订单数量
     */
    @ApiModelProperty(value = "上一维度超时订单数量")
    private Integer previousOverdueOrderQuantity = 0;

    /**
     * 有效订单总数量
     */
    @ApiModelProperty(value = "有效订单总数量")
    private Integer validOrderQuantity = 0;

    /**
     * 上一维度有效订单总数量
     */
    @ApiModelProperty(value = "上一维度有效订单总数量")
    private Integer previousValidOrderQuantity = 0;

    /**
     * 到货及时率
     */
    @ApiModelProperty(value = "到货及时率")
    private String onTimeDeliveryRate;

    /**
     * 上一维度到货及时率
     */
    @ApiModelProperty(value = "上一维度到货及时率")
    private String previousOnTimeDeliveryRate;

    /**
     * 到货及时率环比值(%)
     */
    @ApiModelProperty(value = "环比值(%)")
    private String qoqRatio;

    /**
     * 到货及时率同比值(%)
     */
    @ApiModelProperty(value = "同比值(%)")
    private String yoyRatio;
//
//    /**
//     * 累计到货及时率
//     */
//    @ApiModelProperty(value = "累计到货及时率")
//    private String orderConfirmationDateStart;
}