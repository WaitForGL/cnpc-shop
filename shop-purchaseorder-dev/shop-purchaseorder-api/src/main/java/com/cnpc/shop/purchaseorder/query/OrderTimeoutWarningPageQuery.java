package com.cnpc.shop.purchaseorder.query;


import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderTimeoutWarningPageQuery extends EsPurchaseOrder {

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

    /**
     * 导出id列表
     */
    @ApiModelProperty(value = "导出id列表")
    private List<String> ids;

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

    @ApiModelProperty(value = "ERP发送时间-开始范围")
    private String erpSendTimeStart;
    @ApiModelProperty(value = "ERP发送时间-结束范围")
    private String erpSendTimeEnd;
    @ApiModelProperty(value = "用户类型: 1.集团采购用户，2.采购用户")
    private String userType;

    @ApiModelProperty(value = "预警超时（天）开始")
    private Integer warningStartDay;
    @ApiModelProperty(value = "预警超时（天）截止")
    private Integer warningEndDay;

    @ApiModelProperty(value = "订单超时日期-开始")
    private LocalDate orderExpirationDateStart;
    @ApiModelProperty(value = "订单超时日期-结束")
    private LocalDate orderExpirationDateEnd;
}
