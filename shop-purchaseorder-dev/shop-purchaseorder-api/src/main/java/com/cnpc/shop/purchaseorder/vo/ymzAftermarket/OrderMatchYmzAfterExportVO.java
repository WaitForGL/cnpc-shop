package com.cnpc.shop.purchaseorder.vo.ymzAftermarket;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 云梦泽售后信息数据
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
public class OrderMatchYmzAfterExportVO {

    /**
     * 序号
     */
    @Excel(name = "序号")
    private Integer rowNumber;

    /**
     * 地区公司名称
     */
    @Excel(name = "地区公司名称")
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织名称
     */
    @Excel(name = "内部组织名称")
    @ApiModelProperty(value="内部组织名称")
    private String internalOrganizationName;

    /**
     * 订单号
     */
    @Excel(name = "订单号")
    @ApiModelProperty(value="订单号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @Excel(name = "行项目号")
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 物料编码
     */
    @Excel(name = "物资编码")
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @Excel(name = "物资描述")
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 退回数量
     */
    @Excel(name = "匹配售后数量")
    @ApiModelProperty(value="匹配售后数量")
    private BigDecimal incrementalAfterSaleQuantity;

    /**
     * 匹配售后交易额
     */
    @Excel(name = "匹配售后交易额")
    @ApiModelProperty(value="匹配售后交易额")
    private BigDecimal incrementalAfterSaleTotalPrice;

    /**
     * 匹配售后交易费
     */
    @Excel(name = "匹配售后交易费")
    @ApiModelProperty(value = "匹配售后交易费")
    private BigDecimal incrementalAfterSaleTransactionFee;
}