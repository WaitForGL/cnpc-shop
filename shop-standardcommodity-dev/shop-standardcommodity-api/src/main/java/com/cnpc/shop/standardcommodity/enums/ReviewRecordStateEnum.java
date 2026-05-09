package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum ReviewRecordStateEnum {
    STATE_PASS(1, "通过"),
    STATE_DOUBT(2, "存疑"),
    STATE_RETURN(-1, "会审驳回");

    private final Integer code;
    private final String desc;

    ReviewRecordStateEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ReviewRecordStateEnum fromCode(Integer code) {
        for (ReviewRecordStateEnum ambEnum : ReviewRecordStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
