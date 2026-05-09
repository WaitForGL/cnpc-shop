package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 【采购品类初审结果】枚举
 * @author LXT
 */
@Getter
public enum OperationPreAuditFirstResultEnum {

    //初审、复审使用
    PASS("0", "通过"),
//    PASS_PENDING("0_1", "通过(待处理)"),
    RETURN("1", "驳回"),
    REJECT("2", "拒绝(限制再次提交)"),
    ;
    private final String code;
    private final String desc;

    OperationPreAuditFirstResultEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OperationPreAuditFirstResultEnum fromCode(String code) {
        for (OperationPreAuditFirstResultEnum ambEnum : OperationPreAuditFirstResultEnum.values()) {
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
        for (OperationPreAuditFirstResultEnum stateEnum : OperationPreAuditFirstResultEnum.values()) {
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
        for (OperationPreAuditFirstResultEnum stateEnum : OperationPreAuditFirstResultEnum.values()) {
            if (stateEnum.getDesc().equals(desc)) {
                return stateEnum.getCode();
            }
        }
        return "";
    }
}
