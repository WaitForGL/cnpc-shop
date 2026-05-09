package com.cnpc.shop.xiyu.enums;

import lombok.Getter;

/**
 * 商品同步状态
 * @author admin
 */
@Getter
public enum ProductStateEnum {
    /**
     * 已删除
     */
    STATE_DELETED("-1", "已删除"),
    /**
     * 已下架
     */
    STATE_EXPIRE("0", "已下架"),
    /**
     * 已上架
     */
    STATE_NORMAL("1", "已上架"),
    /**
     * 异常(调用接口获取不到)
     */
    STATE_ABNORMAL("5", "异常");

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
