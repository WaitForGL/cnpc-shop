package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 评审审核操作状态枚举类型
 */
@Getter
public enum EvaluationAuditOperateEnum {
    /**
     * 取消存疑
     */
    CANCEL_QUESTION("1", "取消存疑"),
    /**
     * 存疑
     */
    QUESTION("2", "存疑"),
    /**
     * 会审驳回
     */
    REJECT("-1", "会审驳回"),

    BEFORE_REVIEW("-2", "评审前驳回");

    private final String code;
    private final String desc;

    EvaluationAuditOperateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static EvaluationAuditOperateEnum fromCode(String code) {
        for (EvaluationAuditOperateEnum ambEnum : EvaluationAuditOperateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
