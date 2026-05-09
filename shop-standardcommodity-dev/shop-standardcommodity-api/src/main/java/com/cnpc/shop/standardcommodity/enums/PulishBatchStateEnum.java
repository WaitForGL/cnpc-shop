package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 【是否发布】枚举类型
 */
@Getter
public enum PulishBatchStateEnum {
    /**
     * 是
     */
    YES("1", "已发布"),

    /**
     * 否
     */
    NO("0", "未发布");

    private final String code;
    private final String desc;

    PulishBatchStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static PulishBatchStateEnum fromCode(String code) {
        for (PulishBatchStateEnum ambEnum : PulishBatchStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
