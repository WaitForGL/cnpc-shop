package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * @author LXT
 */

@Getter
public enum BatchLogtypeEnum {
    REQUEST("1", "需求批次"),
    ADJUST("2", "调价批次")
    ;

    private final String code;
    private final String desc;

    BatchLogtypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static BatchLogtypeEnum fromCode(String code) {
        for (BatchLogtypeEnum ambEnum : BatchLogtypeEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
