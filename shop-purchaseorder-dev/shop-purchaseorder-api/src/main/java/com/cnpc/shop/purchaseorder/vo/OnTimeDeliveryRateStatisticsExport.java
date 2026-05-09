package com.cnpc.shop.purchaseorder.vo;


import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OnTimeDeliveryRateStatisticsExport {

    @ExcelProperty("序号")
    @ApiModelProperty(value = "序号")
    private Integer rowNumber;

    /**
     * 供应商名称
     */
    @ExcelProperty("供应商名称")
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 超时订单数量
     */
    @ExcelProperty("超时订单数量")
    @ApiModelProperty(value = "超时订单数量")
    private Integer overdueOrderQuantity = 0;

    /**
     * 有效订单总数量
     */
    @ExcelProperty("有效订单总数量")
    @ApiModelProperty(value = "有效订单总数量")
    private Integer validOrderQuantity = 0;

    /**
     * 到货及时率
     */
    @ExcelProperty("到货及时率")
    @ApiModelProperty(value = "到货及时率")
    private String onTimeDeliveryRate;
}