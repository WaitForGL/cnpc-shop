package com.cnpc.shop.mdgcode.enums;

import lombok.Getter;

/**
 * @author gongzhenhuan
 * @date 2025-1-2 19:03:31
 */

@Getter
public enum ThirdPartyCategoryEnum {

    JINGDONGNAME("jd", "京东");

    private final String code;
    private final String desc;

    ThirdPartyCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ThirdPartyCategoryEnum fromCode(String code) {
        for (ThirdPartyCategoryEnum ambEnum : ThirdPartyCategoryEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
