package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum ProcessAuditRecordTableEnum {
    TABLE_NEEDS_REQUEST_PRE("1", "tb_needs_request_pre表"),
    TABLE_NEEDS_REQUEST("2", "tb_needs_request表"),
    TABLE_OPERATION_AUDIT_PENDING("3", "tb_operation_audit_pending表"),
    TABLE_OPERATION_AUDIT("4", "tb_operation_audit表");

    private final String code;
    private final String desc;

    ProcessAuditRecordTableEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ProcessAuditRecordTableEnum fromCode(String code) {
        for (ProcessAuditRecordTableEnum ambEnum : ProcessAuditRecordTableEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
