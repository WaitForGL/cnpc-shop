package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 【采购品类备审结果】枚举
 * @author LXT
 */
@Getter
public enum OperationPreAuditSecondResultEnum {

    AGREE("11", "同意"),
    DISAGREE("12", "不同意"),
    ;
    private final String code;
    private final String desc;

    OperationPreAuditSecondResultEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OperationPreAuditSecondResultEnum fromCode(String code) {
        for (OperationPreAuditSecondResultEnum ambEnum : OperationPreAuditSecondResultEnum.values()) {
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
        for (OperationPreAuditSecondResultEnum stateEnum : OperationPreAuditSecondResultEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }

    /**
     * 根据desc获取code
     */
    public static String getCodeByDesc(String desc) {
        for (OperationPreAuditSecondResultEnum stateEnum : OperationPreAuditSecondResultEnum.values()) {
            if (stateEnum.getDesc().equals(desc)) {
                return stateEnum.getCode();
            }
        }
        return "";
    }
}
