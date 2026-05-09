package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 评审状态枚举类型
 */
@Getter
public enum EvaluationStateEnum {
    /**
     * 处理中
     */
    UNDERWAY("0", "处理中"),
    /**
     * 通过
     */
    PASS("1", "通过"),
    /**
     * 存疑
     */
    QUESTION("2", "存疑"),
    /**
     * 驳回后再次提交待处理（暂不用）
     */
    PENDING("3", "驳回后再次提交待处理");

    private final String code;
    private final String desc;

    EvaluationStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static EvaluationStateEnum fromCode(String code) {
        for (EvaluationStateEnum ambEnum : EvaluationStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
