package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum EvaluationReviewRecordStatusEnum {

    /**
     * 取消存疑
     */
    CANCEL_QUESTION("1", "通过"),
    /**
     * 存疑
     */
    QUESTION("2", "存疑"),
    /**
     * 会审驳回
     */
    REJECT("-1", "会审驳回");

    private final String code;
    private final String desc;

    EvaluationReviewRecordStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static EvaluationReviewRecordStatusEnum fromCode(String code) {
        for (EvaluationReviewRecordStatusEnum ambEnum : EvaluationReviewRecordStatusEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
