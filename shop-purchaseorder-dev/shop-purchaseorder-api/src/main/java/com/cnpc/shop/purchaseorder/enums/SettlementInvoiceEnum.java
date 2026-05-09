package com.cnpc.shop.purchaseorder.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

/**
 * @author LXT
 */

@Getter
public enum SettlementInvoiceEnum {
    NOT_INVOICED("0", "未开票"),
    PART_INVOICED("1", "部分开票"),
    INVOICED("2", "已开票")
    ;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String des;


    SettlementInvoiceEnum(String code, String des) {
        this.code = code;
        this.des = des;
    }

    /**
     * 根据code 得到对应的 周（几）描述
     *
     * @param code 编号
     * @return 描述
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (SettlementInvoiceEnum order : SettlementInvoiceEnum.values()) {
            if (StringUtils.equals(order.getCode(), code)) {
                result = order.getDes();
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
        for (SettlementInvoiceEnum order : SettlementInvoiceEnum.values()) {
            if (StringUtils.equals(order.getDes(), desc)) {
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
    public static SettlementInvoiceEnum getEnumByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (SettlementInvoiceEnum trans : values()) {
            if (StringUtils.equals(code, trans.getCode())) {
                return trans;
            }
        }
        return null;
    }
}
