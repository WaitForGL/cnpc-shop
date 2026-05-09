package com.cnpc.shop.thirdparty.api.enums;

import lombok.Getter;

/**
 * 商品同步状态
 * @author admin
 */
@Getter
public enum ProductStateEnum {
    STATE_DELETED("-1", "已删除"),
    STATE_EXPIRE("0", "商品不可用"),
    STATE_NORMAL("1", "正常");

    private final String code;
    private final String desc;

    ProductStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static ProductStateEnum fromCode(String code) {
        for (ProductStateEnum ambEnum : ProductStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
