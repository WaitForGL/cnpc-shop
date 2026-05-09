package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

/**
 * 【批次状态】枚举类型：(-1.创建失败、0.创建中、1.创建完成、2.审核中、3.已完成、4.已驳回)
 */
@Getter
public enum ReconciliationBatchStatusEnum {
    FAILED("-1", "创建失败"),
    CREATING("0", "创建中"),
    PROCESSING("1", "创建完成");
//    REVIEW("2", "审核中"),
//    FINISHED("3", "已完成"),
//    REJECTED("4", "已驳回");

    private final String code;
    private final String desc;

    ReconciliationBatchStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ReconciliationBatchStatusEnum fromCode(String code) {
        for (ReconciliationBatchStatusEnum ambEnum : ReconciliationBatchStatusEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
