package com.cnpc.shop.purchaseorder.constant;

import java.time.LocalDate;

/**
 * @author liu2Yuan
 * @date 2025/5/23 9:53
 * @description: 超时统计常量
 */
public interface OverdueStatisticConstant {
    /**
     * 到货及时率统计类型 1 月度 2 季度 3年度
     */
    String DELIVERY_HISTORY_MONTH = "1";
    String DELIVERY_HISTORY_QUARTER = "2";
    String DELIVERY_HISTORY_YEAR= "3";

    /**
     * 超时订单索引
     */
    String OVERDUE_ORDER_ES_NAME= "overdue_purchase_order";

    // 新增：订单状态字段名
    public static final String ORDER_FIELD_PURCHASEORDERSTATUS = "purchaseOrderStatus";

    /**
     * 月份 季度计数
     */
    Integer MONTH_COUNT = 12;
    Integer QUARTER_COUNT = 4;

    /**
     * es查询条件关键字
     */
    String ES_TERMS = "Terms";

    /**
     * 采购单号 与 订单确认月份
     */
    String ORDER_FIELD_PURCHASEORDERNO = "purchaseOrderNo";
    String ORDER_FIELD_ORDERCONFIRMATIONMONTH = "orderConfirmationMonth";

    String SUPPLIER_DICT = "purchase_order_supplier";
    String PROD_INFO_GOODS_TYPE_PURCHASE_DICT = "prod_info_goods_type_purchase";
    String SETTLEMENT_TAX_RATE_DICT = "settlement_tax_rate";

    /**
     * 有效订单确认开始时间
     */
    String VALID_ORDER_CONFIRMATION_DATE_START= "2024-07-14 00:00:00";

    /**
     * 超时时间开始范围上限
     */
     String OVERDUE_START_TIME = "2024-07-14 00:00:00";
     LocalDate OVERDUE_START_DATE = LocalDate.of(2024, 7, 14);

    /**
     * 累计到货及时率开始日期
     */
    LocalDate CUMULATIVE_DUE_START_DATE = LocalDate.of(2025, 7, 22);
    String CUMULATIVE_DUE_START_DATE_STR = "2025-07-22 00:00:00";
    String CUMULATIVE_DUE_START_DATE_STR_CREATED = "2025-07-22 00:00:00";

    /**
     * 地区公司字段
     */
    String ORDER_FIELD_REGION_COMPANY = "regionCompany";

    /**
     * 供应商编码字段
     */
    String ORDER_FIELD_SUPPLIER_CODE = "supplierCode";

}
