package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 【是否】枚举类型
 * @author LXT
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

    /**
     * 根据code获取desc
     */
    public static String getDescByCode(String code) {
        for (WhetherEnum stateEnum : WhetherEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }

    /**
     * 根据desc获取code
     */
    public static String getCodeByDesc(String desc) {
        for (WhetherEnum stateEnum : WhetherEnum.values()) {
            if (stateEnum.getDesc().equals(desc)) {
                return stateEnum.getCode();
            }
        }
        return "";
    }
}
