package com.cnpc.shop.purchaseorder.query.overdueorder;

import com.cnpc.shop.purchaseorder.entity.EsOverduePurchaseOrder;
import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/17 10:58
 * @description: 超时订单统计查询条件
 */
@Getter
@Setter
@ToString
public class NewOverdueOrderPageQuery extends EsOverduePurchaseOrder {

//    @ApiModelProperty(value = "采购订单编号")
//    private String purchaseOrderNo;

//    @ApiModelProperty(value = "地区公司")
//    private String regionCompany;

//    @ApiModelProperty(value = "地区公司名称")
//    private String regionCompanyName;

//    @ApiModelProperty(value = "供应商名称")
//    private String supplierName;
//
//    @ApiModelProperty(value = "采购订单状态")
//    private String purchaseOrderStatus;

    @ApiModelProperty(value = "预计发货时间开始")
    private LocalDate expectDeliveryTimeStart;

    @ApiModelProperty(value = "预计发货时间结束")
    private LocalDate expectDeliveryTimeEnd;

    @ApiModelProperty(value = "订单发现超时时间开始")
    private LocalDate orderTimeoutDateStart;

    @ApiModelProperty(value = "订单发现超时时间结束")
    private LocalDate orderTimeoutDateEnd;

    @ApiModelProperty(value = "订单创建日期-开始范围")
    private String orderCreationDateStart;
    @ApiModelProperty(value = "订单创建日期-结束范围")
    private String orderCreationDateEnd;

    @ApiModelProperty(value = "订单确认日期-开始范围")
    private String orderConfirmationDateStart;
    @ApiModelProperty(value = "订单确认日期-结束范围")
    private String orderConfirmationDateEnd;

    @ApiModelProperty(value = "订单取消日期-开始范围")
    private String orderCancellationDateStart;
    @ApiModelProperty(value = "订单取消日期-结束范围")
    private String orderCancellationDateEnd;

    @ApiModelProperty(value = "草稿时间-开始范围")
    private String draftTimeStart;
    @ApiModelProperty(value = "草稿时间-结束范围")
    private String draftTimeEnd;

    @ApiModelProperty(value = "分页类型")
    private String pageType;

    /**
     * 是否下一页: 当前页 0 ,下一页 1 , 上一页-1
     */
    @ApiModelProperty(value = "是否下一页: 当前页 0, 下一页 1, 上一页-1")
    private String nxtPage;

    /**
     * 下一页索引
     */
    @ApiModelProperty(value = "下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 当前页数量
     */
    @ApiModelProperty(value = "当前页数量")
    private Integer size;
}
