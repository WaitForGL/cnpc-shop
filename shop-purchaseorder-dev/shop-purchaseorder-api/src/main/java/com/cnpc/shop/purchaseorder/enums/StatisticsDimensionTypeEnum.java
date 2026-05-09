package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

@Getter
public enum StatisticsDimensionTypeEnum {
    MONTHLY("1", "月度"),
    QUARTERLY("2", "季度"),
    YEARLY("3", "年度"),
    DATE("4", "日期");

    private final String code;
    private final String desc;

    StatisticsDimensionTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static StatisticsDimensionTypeEnum fromCode(String code) {
        for (StatisticsDimensionTypeEnum typeEnum : StatisticsDimensionTypeEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }

    // 根据code获取枚举对象
    public static String getDescByCode(String code) {
        for (StatisticsDimensionTypeEnum typeEnum : StatisticsDimensionTypeEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum.getDesc();
            }
        }
        return "";
    }

    // 根据code获取枚举对象
    public static String getCodeByDesc(String desc) {
        for (StatisticsDimensionTypeEnum typeEnum : StatisticsDimensionTypeEnum.values()) {
            if (typeEnum.getDesc().equals(desc)) {
                return typeEnum.getCode();
            }
        }
        return "";
    }
}
