package com.cnpc.shop.purchaseorder.query;


import com.cnpc.shop.purchaseorder.entity.EsPurchaseOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Setter
@Getter
@ToString
public class PurchaseOrderPageQuery extends EsPurchaseOrder {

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

    @ApiModelProperty(value = "状态")
    private String status;


}
