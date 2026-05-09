package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

/**
 * 调价批次状态
 */
@Getter
public enum AdjustBatchStateEnum {

    STATE_CREATING_FAIL("-1", "创建失败"),
    STATE_CREATING("0", "创建中"),
    STATE_ADJUSTING("1", "调价中"),
//    STATE_EVALUATING("2", "评审中"),
    STATE_PUBLICLY("3", "待公示"),
    STATE_RELEASED("4", "待发布"),
    STATE_CONFIRMED("5", "待确认"),
    STATE_FINISH("6", "调价完成");
    private final String code;
    private final String desc;

    AdjustBatchStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AdjustBatchStateEnum fromCode(String code) {
        for (AdjustBatchStateEnum ambEnum : AdjustBatchStateEnum.values()) {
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
        for (AdjustBatchStateEnum stateEnum : AdjustBatchStateEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }
}
