package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * @author gongzhenhuan
 */

@Getter
public enum EquipmentApprovedStatusEnum {
    /**
     * 通过
     */
    APPROVE("1", "通过"),
    /**
     * 驳回
     */
    REJECT("2", "驳回"),
    /**
     * 未评审
     */
    NOT_REVIEW("0", "未评审");

    private final String code;
    private final String desc;

    EquipmentApprovedStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取desc
     * @param code code
     * @return desc
     */
    public static String getDesc(String code) {
        for (EquipmentApprovedStatusEnum ambEnum : EquipmentApprovedStatusEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum.getDesc();
            }
        }
        throw new IllegalArgumentException("无法识别的状态");
    }

    /**
     * 根据code获取desc
     * @param desc desc
     * @return code
     */
    public static String getCode(String desc) {
        for (EquipmentApprovedStatusEnum ambEnum : EquipmentApprovedStatusEnum.values()) {
            if (ambEnum.getDesc().equals(desc)) {
                return ambEnum.getCode();
            }
        }
        throw new IllegalArgumentException("无法识别的状态");
    }
}
