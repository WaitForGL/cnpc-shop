package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 *  rpa系统A码查询记录表
 * 【抓取结果】枚举类型
 * @author LXT
 */
@Getter
public enum AlphaCodeRecordStatusEnum {
    GRABBING ("0", "抓取中"),
    GRABBED_SUCCESS  ("1", "抓取成功"),
    GRABBED_EMPTY ("2", "抓取为空"),
    GRABBED_FAIL ("3", "抓取失败"),
    ;

    private final String code;
    private final String desc;

    AlphaCodeRecordStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AlphaCodeRecordStatusEnum fromCode(String code) {
        for (AlphaCodeRecordStatusEnum ambEnum : AlphaCodeRecordStatusEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
