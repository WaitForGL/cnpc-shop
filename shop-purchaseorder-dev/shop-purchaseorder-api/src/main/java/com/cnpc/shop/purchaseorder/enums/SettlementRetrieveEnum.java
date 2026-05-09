package com.cnpc.shop.purchaseorder.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

/**
 * @author LXT
 */

@Getter
public enum SettlementRetrieveEnum {
    NOT_RETRIEVED("0", "未回款"),
    PART_RETRIEVED("1", "部分回款"),
    RETRIEVED("2", "已回款")
    ;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String des;


    SettlementRetrieveEnum(String code, String des) {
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
        for (SettlementRetrieveEnum order : SettlementRetrieveEnum.values()) {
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
        for (SettlementRetrieveEnum order : SettlementRetrieveEnum.values()) {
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
    public static SettlementRetrieveEnum getEnumByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (SettlementRetrieveEnum trans : values()) {
            if (StringUtils.equals(code, trans.getCode())) {
                return trans;
            }
        }
        return null;
    }
}
