package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * 上下架状态
 * @author LXT
 */
@Getter
public enum ShelfStateEnum {

    REMOVE_FROM_SHELF("0", "已下架"),
    PUT_ON_SHELF("1", "已上架"),
    NOT_ON_SHELF_TEMPORARILY("2", "暂不上架"),
    ;
    private final String code;
    private final String desc;

    ShelfStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ShelfStateEnum fromCode(String code) {
        for (ShelfStateEnum ambEnum : ShelfStateEnum.values()) {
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
        for (ShelfStateEnum stateEnum : ShelfStateEnum.values()) {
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
        for (ShelfStateEnum stateEnum : ShelfStateEnum.values()) {
            if (stateEnum.getDesc().equals(desc)) {
                return stateEnum.getCode();
            }
        }
        return "";
    }
}
