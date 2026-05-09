package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

/**
 * 【超时原因】枚举类型
 * @author LXT
 */
@Getter
public enum OrderStateEnum {
    PENDING_SEND("待发货", ""),
    PENDING_RECEIVE("待收货", ""),
    PENDING_SETTLEMENT("待结算", ""),
    COMPLETION("交易完成", ""),
    ;

    private final String code;
    private final String desc;

    OrderStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OrderStateEnum fromCode(String code) {
        for (OrderStateEnum ambEnum : OrderStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        return null;
    }

    // 根据code获取枚举对象
    public static String getDescByCode(String code) {
        for (OrderStateEnum ambEnum : OrderStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum.getDesc();
            }
        }
        return "";
    }

    // 根据code获取枚举对象
    public static String getCodeByDesc(String desc) {
        for (OrderStateEnum ambEnum : OrderStateEnum.values()) {
            if (ambEnum.getDesc().equals(desc)) {
                return ambEnum.getCode();
            }
        }
        return "";
    }
}
