package com.cnpc.shop.purchaseorder.vo;


import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OnTimeDeliveryRateStatisticsExportVO {

    @Excel(name = "序号")
    @ApiModelProperty(value = "序号")
    private Integer rowNumber;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 年
     */
    @Excel(name = "年")
    @ApiModelProperty(value="年")
    private Integer year;

    /**
     * 季度
     */
    @Excel(name = "季度")
    @ApiModelProperty(value="季度")
    private Integer quarter;

    /**
     * 月
     */
    @Excel(name = "月")
    @ApiModelProperty(value="月")
    private Integer month;

    /**
     * 超过10天未到货的订单数量
     */
    @Excel(name = "超过10天未到货的订单数量")
    @ApiModelProperty(value="超过10天未到货的订单数量")
    private Long unreceivedQuantity = 0L;

    /**
     * 到货超过10天的订单数量
     */
    @Excel(name = "到货超过10天的订单数量")
    @ApiModelProperty(value="到货超过10天的订单数量")
    private Long excessiveDeliveryTimeQuantity = 0L;

    /**
     * 超时订单数量
     */
    @Excel(name = "超时订单数量")
    @ApiModelProperty(value = "超时订单数量")
    private Long overdueOrderQuantity = 0L;

    /**
     * 上一维度超时订单数量
     */
    @Excel(name = "上一维度超时订单数量")
    @ApiModelProperty(value = "上一维度超时订单数量")
    private Long previousOverdueOrderQuantity = 0L;

    /**
     * 有效订单总数量
     */
    @Excel(name = "有效订单总数量")
    @ApiModelProperty(value = "有效订单总数量")
    private Long validOrderQuantity = 0L;

    /**
     * 上一维度有效订单总数量
     */
    @Excel(name = "上一维度有效订单总数量")
    @ApiModelProperty(value = "上一维度有效订单总数量")
    private Long previousValidOrderQuantity = 0L;

    /**
     * 到货及时率
     */
    @Excel(name = "到货及时率")
    @ApiModelProperty(value = "到货及时率")
    private String onTimeDeliveryRate;

    /**
     * 上一维度到货及时率
     */
    @Excel(name = "上一维度到货及时率")
    @ApiModelProperty(value = "上一维度到货及时率")
    private String previousOnTimeDeliveryRate;

    /**
     * 到货及时率环比值(%)
     */
    @Excel(name = "环比值")
    @ApiModelProperty(value = "环比值(%)")
    private String qoqRatio;

    /**
     * 到货及时率同比值(%)
     */
    @Excel(name = "同比值")
    @ApiModelProperty(value = "同比值(%)")
    private String yoyRatio;


    /**
     * 累计到货及时率
     */
    @Excel(name = "累计到货及时率")
    @ApiModelProperty(value = "累计到货及时率")
    private String orderConfirmationDateStart;
}