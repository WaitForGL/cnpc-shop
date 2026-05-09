package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

/**
 * 调价-评审批次状态 0 待评审 1 评审中 2 会审中 3 完成
 */
@Getter
public enum AdjustEvaluationBatchStateEnum {

    STATE_NOT_STARTED("0", "待评审"),
    STATE_UNDER_REVIEW("1", "评审中"),
    STATE_JOINT_HEARING("2", "会审中"),
    STATE_COMPLETE("3", "完成");

    private final String code;
    private final String desc;

    AdjustEvaluationBatchStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AdjustEvaluationBatchStateEnum fromCode(String code) {
        for (AdjustEvaluationBatchStateEnum ambEnum : AdjustEvaluationBatchStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }

    /**
     * 根据code获取desc
     */
    public static String getDescByCode(String code) {
        for (AdjustEvaluationBatchStateEnum stateEnum : AdjustEvaluationBatchStateEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }
}
