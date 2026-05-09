package com.cnpc.shop.workorder.enums;

import lombok.Getter;

/**
 * 工单类型1：问题 2：投诉
 * @author LXT
 */
@Getter
public enum OrderTypeEnum {
    /**
     * 工单类型
     */
    QUESTION("1", "问题"),
    COMPLAINT("2", "投诉");

    private final String code;
    private final String desc;

    OrderTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    /**
     * 根据code 得到对应的描述
     *
     * @param code
     * @return
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (OrderTypeEnum order : OrderTypeEnum.values()) {
            if (order.getCode().equals(code)) {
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
        for (OrderTypeEnum order : OrderTypeEnum.values()) {
            if (order.getDesc().equals(desc)) {
                result = order.getCode();
                break;
            }
        }
        return result;
    }

    /**
     * 根据code 得到枚举
     *
     * @param code
     * @return
     */
    public static OrderTypeEnum getEnumByCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrderTypeEnum trans : values()) {
            if (trans.getCode().equals(code)) {
                return trans;
            }
        }
        return null;
    }
}