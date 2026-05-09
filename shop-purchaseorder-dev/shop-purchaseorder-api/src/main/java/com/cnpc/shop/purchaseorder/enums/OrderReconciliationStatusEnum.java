package com.cnpc.shop.purchaseorder.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

/**
 * @author LXT
 */

@Getter
public enum OrderReconciliationStatusEnum {
    RECEIVABLE("1", "应收订单"),
    AFTER_SALES("2", "售后订单(退款)"),
    CONTROVERSY("3", "争议订单"),
    ARTIFICIAL_CANCEL("4", "人工取消订单"),
    ;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String desc;


    OrderReconciliationStatusEnum(String code, String des) {
        this.code = code;
        this.desc = des;
    }

    /**
     * 根据code 得到对应的 周（几）描述
     *
     * @param code 编号
     * @return 描述
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (OrderReconciliationStatusEnum order : OrderReconciliationStatusEnum.values()) {
            if (StringUtils.equals(order.getCode(), code)) {
                result = order.getDesc();
                break;
            }
        }
        return result;
    }

    /**
     * 根据描述 得到对应的code
     *
     * @param desc
     * @return
     */
    public static String getCodeByDes(String desc) {
        String result = null;
        for (OrderReconciliationStatusEnum order : OrderReconciliationStatusEnum.values()) {
            if (StringUtils.equals(order.getDesc(), desc)) {
                result = order.getCode();
                break;
            }
        }
        return result;
    }

    /**
     * 根据code 得到枚举
     *
     * @param code 编号
     * @return 枚举
     */
    public static OrderReconciliationStatusEnum getEnumByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (OrderReconciliationStatusEnum trans : values()) {
            if (StringUtils.equals(code, trans.getCode())) {
                return trans;
            }
        }
        return null;
    }
}
