package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum MergeLevelEnum {
    PURCHASE_MANAGER_MERGE_STATE(1, "电商采购管理员合并"),
    ONLINE_RETAILERS_MERGE_STATE_FIRST(2, "运营专员初次合并"),
    ONLINE_RETAILERS_MERGE_STATE_APPLY(3, "运营专员二次合并");

    private final Integer code;
    private final String desc;

    MergeLevelEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static MergeLevelEnum fromCode(Integer code) {
        for (MergeLevelEnum ambEnum : MergeLevelEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
