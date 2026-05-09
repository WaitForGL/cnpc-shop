package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 提报类型枚举
 */
@Getter
public enum SubmissionTypeEnum {
    //报类型 1有商品填报 2第三方商品池无商品填报
    /**
     * 有商品提报
     */
    HAVA_GOODS_SUBMISSION("1", "有商品填报"),

    /**
     * 无商品提报
     */
    NO_GOODS_SUBMISSION("2", "无商品填报");

    private final String code;
    private final String desc;

    SubmissionTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static SubmissionTypeEnum fromCode(String code) {
        for (SubmissionTypeEnum ambEnum : SubmissionTypeEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
