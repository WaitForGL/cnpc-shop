package com.cnpc.shop.purchaseorder.constant;

public interface MetaDataSyncConstant {

    String TYPE_INSERT = "insert";
    String TYPE_UPDATE = "update";
    String TYPE_DELETE = "delete";
    /**
     * 订单表
     */
    String TABLE_NAME_ORDER = "tb_main_meta_order";
    /**
     * 订单商品表
     */
    String TABLE_NAME_ORDER_GOODS = "tb_meta_order_goods";
    /**
     * 订单售后单表
     */
    String TABLE_NAME_AFTER_SALES_ORDER = "tb_meta_after_sales_order";
    /**
     * 订单售后单-商品信息
     */
    String TABLE_NAME_AFTER_SALES_ORDER_GOODS = "tb_meta_after_sales_order_goods";
    /**
     * 结算单信息表
     */
    String TABLE_NAME_STATEMENT = "tb_main_meta_statement";
    /**
     * 结算单的发票信息
     */
    String TABLE_NAME_STATEMENT_INVOICE = "tb_meta_statement_invoice";
    /**
     * 结算单订单关联表
     */
    String TABLE_NAME_STATEMENT_ORDER = "tb_meta_statement_order";
    /**
     * 物流信息
     */
    String TABLE_NAME_LOGISTICS = "tb_main_meta_logistics";
    /**
     * 订单物流商品表
     */
    String TABLE_NAME_LOGISTICS_GOODS = "tb_meta_logistics_goods";
    /**
     * 物流签收信息表
     */
    String TABLE_NAME_LOGISTICS_SIGN = "tb_meta_logistics_sign";
    /**
     * 物流轨迹
     */
    String TABLE_NAME_LOGISTICS_TRACKING = "tb_meta_logistics_tracking";
    /**
     * 订单核销主表
     */
    String TABLE_NAME_VERIFICATION = "tb_main_meta_verification";
    /**
     * 订单核销流水表
     */
    String TABLE_NAME_VERIFICATION_FLOW = "tb_meta_verification_flow";
}