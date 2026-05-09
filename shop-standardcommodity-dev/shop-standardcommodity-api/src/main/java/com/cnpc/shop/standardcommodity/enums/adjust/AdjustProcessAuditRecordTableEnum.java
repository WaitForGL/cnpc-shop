package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

@Getter
public enum AdjustProcessAuditRecordTableEnum {
    TABLE_NEEDS_REQUEST_PRE("1", "tb_needs_request_pre表"),
    TABLE_NEEDS_REQUEST("2", "tb_adjust_needs_request表");

    private final String code;
    private final String desc;

    AdjustProcessAuditRecordTableEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AdjustProcessAuditRecordTableEnum fromCode(String code) {
        for (AdjustProcessAuditRecordTableEnum ambEnum : AdjustProcessAuditRecordTableEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
