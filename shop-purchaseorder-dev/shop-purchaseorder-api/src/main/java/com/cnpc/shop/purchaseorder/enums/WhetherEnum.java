package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

/**
 * 【是否】枚举类型
 */
@Getter
public enum WhetherEnum {
    /**
     * 是
     */
    YES("1", "是"),

    /**
     * 否
     */
    NO("0", "否");

    private final String code;
    private final String desc;

    WhetherEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static WhetherEnum fromCode(String code) {
        for (WhetherEnum ambEnum : WhetherEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
