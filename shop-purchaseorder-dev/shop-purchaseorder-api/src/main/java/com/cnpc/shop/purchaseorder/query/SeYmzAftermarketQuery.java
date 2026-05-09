package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 云梦泽售后订单表
 *
 * @author yangmingquan
 * @date 2025-08-20 13:42:21
 */
@Data
public class SeYmzAftermarketQuery{

    /**
     * ids
     */
    @ApiModelProperty(value="ids")
    private List<Long> ids;

    /**
     * 订单号
     */
    @ApiModelProperty(value="订单号")
    private String orderNo;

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

//    /**
//     * 退回原因
//     */
//    @ApiModelProperty(value="退回原因")
//    private String returnReason;
//
//    /**
//     * 退回发起人
//     */
//    @ApiModelProperty(value="退回发起人")
//    private String returnInitiator;
//
//    /**
//     * 联系方式
//     */
//    @ApiModelProperty(value="联系方式")
//    private String contactInfo;
//
//    /**
//     * 退回地址
//     */
//    @ApiModelProperty(value="退回地址")
//    private String returnAddress;

    /**
     * 物料编码
     */
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 商品编码
     */
    @ApiModelProperty(value="商品编码")
    private String productCode;

    /**
     * 商品名称
     */
    @ApiModelProperty(value="商品名称")
    private String productName;

//    /**
//     * 退回数量
//     */
//    @ApiModelProperty(value="退回数量")
//    private BigDecimal returnQuantity;

    /**
     * 开始发起时间
     */
    @ApiModelProperty(value="开始发起时间")
    private LocalDateTime startTime;

    /**
     * 结束发起时间
     */
    @ApiModelProperty(value="结束发起时间")
    private LocalDateTime endTime;

    /**
     * 开始导入时间
     */
    @ApiModelProperty(value="开始导入时间")
    private LocalDateTime startImportTime;

    /**
     * 结束导入时间
     */
    @ApiModelProperty(value="结束导入时间")
    private LocalDateTime endImportTime;

    /**
     * 行项目号
     */
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 行项目号状态：1.有行项目，0.无行项目
     */
    @ApiModelProperty(value="行项目号状态：1.有行项目，0.无行项目")
    private String existLineItemNo;

    /**
     * 售后订单状态:0.未匹配，1.已售后
     */
    @ApiModelProperty(value="售后订单状态:0.未匹配，1.已售后")
    private String status;

}
