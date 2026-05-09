package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2025/8/5 10:17
 * @description: 售后订单vo对账使用
 */
@Data
public class AfterSalesOrderVO {

    /**
     * 发起时间(售后时间)
     */
    @ApiModelProperty(value = "发起时间(售后时间)")
    private LocalDateTime afterSalesTime;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 退回原因
     */
    @ApiModelProperty(value="退回原因")
    private String applyReason;

    /**
     * 退回发起人
     */
    @ApiModelProperty(value="退回发起人")
    private String applicant;

    /**
     * 联系方式
     */
    @ApiModelProperty(value="联系方式")
    private String applicantMobile;

//    /**
//     * 退回地址
//     */
//    @ApiModelProperty(value="退回地址")
//    private String ;

    /**
     * 物资编码
     */
    @ApiModelProperty(value="物资编码26码")
    private String itemCode;

    /**
     * 商品编码
     */
    @ApiModelProperty(value="商品编码")
    private String goodsSku;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String materialDescription;

    /**
     * 商品数量
     */
    @ApiModelProperty(value="商品数量")
    private BigDecimal goodsNum;
}
