package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

/**
 * 调价批次状态
 * @author LXT
 */
@Getter
public enum PublishBatchTypeEnum {

    REQUEST("1", "需求发布批次"),
    ADJUST("2", "调价发布批次")
    ;
    private final String code;
    private final String desc;

    PublishBatchTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static PublishBatchTypeEnum fromCode(String code) {
        for (PublishBatchTypeEnum ambEnum : PublishBatchTypeEnum.values()) {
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
        for (PublishBatchTypeEnum stateEnum : PublishBatchTypeEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }
}
