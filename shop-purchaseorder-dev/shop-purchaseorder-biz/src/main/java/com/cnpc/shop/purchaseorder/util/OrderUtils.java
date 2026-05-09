package com.cnpc.shop.purchaseorder.util;


/**
 * @author lxt
 */
public class OrderUtils {

    private OrderUtils() {}

    /**
     * @param purchaseOrderNo 订单号
     * @param lineItemNo      行项目
     */
    public static String getOrderEsId(String purchaseOrderNo, String lineItemNo) {
        // 保留code的位数
        return purchaseOrderNo + "_" + lineItemNo;
    }
}
