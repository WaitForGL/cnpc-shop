package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

/**
 * es商品调价状态【待调价、已调价】
 * @author LXT
 */
@Getter
public enum AdjustProcessStateEnum {

    NOT_ADJUST("0", "待调价"),
    ADJUST("1", "已调价")
    ;
    private final String code;
    private final String desc;

    AdjustProcessStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AdjustProcessStateEnum fromCode(String code) {
        for (AdjustProcessStateEnum ambEnum : AdjustProcessStateEnum.values()) {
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
        for (AdjustProcessStateEnum stateEnum : AdjustProcessStateEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }
}
