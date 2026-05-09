package com.cnpc.shop.purchaseorder.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeYmzAftermarketExportDTO implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 失败原因
     */
    private String errorMsg;


    /**
     * 订单号
     */
//    @Excel(name = "订单号")
    @ExcelProperty(value =  "订单号")
    @ApiModelProperty(value="订单号")
    private String orderNo;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商名称")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 退回原因
     */
    @ExcelProperty(value = "退回原因")
    @ApiModelProperty(value="退回原因")
    private String returnReason;

    /**
     * 退回发起人
     */
    @ApiModelProperty(value="退回发起人")
    @ExcelProperty(value = "退回发起人")
    private String returnInitiator;

    /**
     * 联系方式
     */
    @ExcelProperty(value = "联系方式")
    @ApiModelProperty(value="联系方式")
    private String contactInfo;

    /**
     * 退回地址
     */
    @ExcelProperty(value = "退回地址")
    @ApiModelProperty(value="退回地址")
    private String returnAddress;

    /**
     * 商品编码
     */
    @ExcelProperty(value = "商品编码")
    @ApiModelProperty(value="商品编码")
    private String productCode;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    @ApiModelProperty(value="商品名称")
    private String productName;

    /**
     * 退回数量
     */
    @ExcelProperty(value = "退回数量")
    @ApiModelProperty(value="退回数量")
    private BigDecimal returnQuantity;

    /**
     * 发起时间
     */
//    @ExcelProperty(value = "发起时间",importFormat = "yyyy-MM-dd HH:mm:ss", databaseFormat = "yyyy-MM-dd HH:mm:ss", exportFormat = "yyyy-MM-dd HH:mm:ss", width = 30)
    @ExcelProperty(value = "发起时间")
    @ApiModelProperty(value="发起时间")
    private String initiationTime;

    /**
     * 唯一签名(订单号+物料编码+发起时间)
     */
    @ApiModelProperty(value="唯一签名(订单号+物料编码+发起时间)")
    private String uniqueSign;
}
