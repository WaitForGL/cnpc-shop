package com.cnpc.shop.xiyu.enums;

import lombok.Getter;

/**
 * 西域消息类型:2.商品价格变更,4.商品上下架变更消息,6.商品池内商品添加、删除消息,16.商品信息变更
 *
 * @author admin
 */
@Getter
public enum XyMessageEnum {
    PRICE_CHANGE("2", "商品价格变更"),
    OFF_RACK_CHANGE("4", "商品上下架变更消息"),
    ADD_DELETE_CHANGE("6", "商品添加、删除"),
    INFO_CHANGE("16", "商品信息变更"); // 商品介绍及规格参数变更消息

    private final String code;
    private final String desc;

    XyMessageEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static XyMessageEnum fromCode(String code) {
        for (XyMessageEnum ambEnum : XyMessageEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
