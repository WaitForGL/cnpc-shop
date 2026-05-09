package com.cnpc.shop.purchaseorder.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 云梦泽售后信息失败数据
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
public class YmzAftermarketExportVO implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    @ApiModelProperty(value = "行号")
    private Integer rowNum;

    /**
     * 错误信息
     */
    @Excel(name = "错误信息")
    @ApiModelProperty(value = "错误信息")
    private String errorMsg;

    /**
     * 序号
     */
    @Excel(name = "序号")
    private Integer rowNumber;

    /**
     * 订单号
     */
    @Excel(name = "订单号")
    @ApiModelProperty(value="订单号")
    private String orderNo;

    /**
     * 物料编码
     */
    @Excel(name = "物料编码")
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 供应商名称
     */
    @Excel(name = "供应商名称")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 退回原因
     */
    @Excel(name = "退回原因")
    @ApiModelProperty(value="退回原因")
    private String returnReason;

    /**
     * 退回发起人
     */
    @ApiModelProperty(value="退回发起人")
    @Excel(name = "退回发起人")
    private String returnInitiator;

    /**
     * 联系方式
     */
    @Excel(name = "联系方式")
    @ApiModelProperty(value="联系方式")
    private String contactInfo;

    /**
     * 退回地址
     */
    @Excel(name = "退回地址")
    @ApiModelProperty(value="退回地址")
    private String returnAddress;

    /**
     * 商品编码
     */
    @Excel(name = "商品编码")
    @ApiModelProperty(value="商品编码")
    private String productCode;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ApiModelProperty(value="商品名称")
    private String productName;

    /**
     * 退回数量
     */
    @Excel(name = "退回数量")
    @ApiModelProperty(value="退回数量")
    private BigDecimal returnQuantity;

    /**
     * 发起时间
     */
    @Excel(name = "发起时间",importFormat = "yyyy-MM-dd HH:mm:ss", databaseFormat = "yyyy-MM-dd HH:mm:ss", exportFormat = "yyyy-MM-dd HH:mm:ss", width = 30)
    @ApiModelProperty(value="发起时间")
    private String initiationTime;

    /**
     * 唯一签名(订单号+物料编码+发起时间)
     */
    @ApiModelProperty(value="唯一签名(订单号+物料编码+发起时间)")
    private String uniqueSign;

}
