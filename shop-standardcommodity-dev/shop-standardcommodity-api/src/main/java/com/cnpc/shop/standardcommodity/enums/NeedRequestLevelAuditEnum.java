package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * @author LXT
 */

@Getter
public enum NeedRequestLevelAuditEnum {

    UNAUDITED("1", "未审核"),
    PASSED("2", "通过"),
    REJECTED("3", "拒绝"),
    ;
    private final String code;
    private final String desc;

    NeedRequestLevelAuditEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static NeedRequestLevelAuditEnum fromCode(String code) {
        for (NeedRequestLevelAuditEnum ambEnum : NeedRequestLevelAuditEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
