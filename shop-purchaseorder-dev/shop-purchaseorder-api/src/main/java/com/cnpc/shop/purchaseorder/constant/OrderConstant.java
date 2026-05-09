package com.cnpc.shop.purchaseorder.constant;

/**
 * @author liu2Yuan
 * @date 2025/5/23 9:53
 * @description: 订单常量
 */
public interface OrderConstant {
    /**
     * 订单数据来源，比如物采2.0与云梦泽
     */
    String DATASOURCE_WC = "wc";
    String DATASOURCE_YMZ = "ymz";

    /**
     * 开票申请前缀
     */
    String INVOICE_SERIAL_NUMBER_PRE = "KP";

    /**
     * 结算单前缀
     */
    String SETTLEMENT_CODE_PRE = "JS";

    /**
     * 回款单前缀
     */
    String RETRIEVE_CODE_PRE = "HK";

    /**
     * 对账批次初审人员
     */
    String ROLE_CODE_SE_BATCH_FIRST_AUDIT = "SE_BATCH_FIRST_AUDIT";

    /**
     * 对账批次复审人员
     */
    String ROLE_CODE_SE_BATCH_RE_AUDIT = "SE_BATCH_RE_AUDIT";

    /**
     * 对账批次删除初审人员
     */
    String ROLE_CODE_SE_BAT_DEL_FST_AUD = "SE_BAT_DEL_FST_AUD";
}
