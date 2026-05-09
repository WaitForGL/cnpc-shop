package com.cnpc.shop.xiyu.dto;

import lombok.Data;

/**
 * 消息体：订单/包裹/发票/售后等
 */
@Data
public class MsgOrderDTO {
    private String orderId;
    private String packageId;
    private String serviceId;
    private String invoiceId;
    private String inquiryNo;
    private String state;
    private String orderType;
    private String cancelType;
    private String cancelReason;
}