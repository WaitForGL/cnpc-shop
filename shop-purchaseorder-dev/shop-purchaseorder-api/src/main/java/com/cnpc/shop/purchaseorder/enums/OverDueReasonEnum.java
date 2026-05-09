package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

/**
 * 【超时原因】枚举类型
 * @author LXT
 */
@Getter
public enum OverDueReasonEnum {
    PENDING("0", "待处理"),
    PROCESSING("1", "处理中"),
    EXPIRED_SHIPPED("2", "超时已发货"),
    PRODUCT_SOURCING("3", "商品寻源"),
    PRODUCT_DISCONTINUATION("4", "商品停产"),
    OTHER_REASON("5", "其他原因"),
    SYSTEM_REASON("6", "系统问题"),
    ;

    private final String code;
    private final String desc;

    OverDueReasonEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OverDueReasonEnum fromCode(String code) {
        for (OverDueReasonEnum ambEnum : OverDueReasonEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        return null;
    }

    // 根据code获取枚举对象
    public static String getDescByCode(String code) {
        for (OverDueReasonEnum ambEnum : OverDueReasonEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum.getDesc();
            }
        }
        return "";
    }

    // 根据code获取枚举对象
    public static String getCodeByDesc(String desc) {
        for (OverDueReasonEnum ambEnum : OverDueReasonEnum.values()) {
            if (ambEnum.getDesc().equals(desc)) {
                return ambEnum.getCode();
            }
        }
        return "";
    }
}
