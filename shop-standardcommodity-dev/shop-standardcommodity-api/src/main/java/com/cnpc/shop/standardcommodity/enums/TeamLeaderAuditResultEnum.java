package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 【组长单位初审结果】枚举
 * @author LXT
 */
@Getter
public enum TeamLeaderAuditResultEnum {

    //初审、复审使用
    PASS("0", "通过"),
//    RETURN("1", "退回运营机构"),
    RETURN_ON_SHELF("1_1", "退回品类审核组"),
    ;
    private final String code;
    private final String desc;

    TeamLeaderAuditResultEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static TeamLeaderAuditResultEnum fromCode(String code) {
        for (TeamLeaderAuditResultEnum ambEnum : TeamLeaderAuditResultEnum.values()) {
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
        for (TeamLeaderAuditResultEnum stateEnum : TeamLeaderAuditResultEnum.values()) {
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
        for (TeamLeaderAuditResultEnum stateEnum : TeamLeaderAuditResultEnum.values()) {
            if (stateEnum.getDesc().equals(desc)) {
                return stateEnum.getCode();
            }
        }
        return "";
    }
}
