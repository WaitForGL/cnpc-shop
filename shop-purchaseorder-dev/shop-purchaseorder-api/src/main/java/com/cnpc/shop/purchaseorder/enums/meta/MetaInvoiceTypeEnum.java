package com.cnpc.shop.purchaseorder.enums.meta;

import lombok.Getter;

/**
 * 元数据【发票类型】枚举类型
 * @author LXT
 */
@Getter
public enum MetaInvoiceTypeEnum {
    VAT_INVOICE("1", "增票"),
    REGULAR_INVOICE("2", "普票"),
    ELECTRONIC_INVOICE("3", "电子发票"),
    ELECTRONIC_SPECIAL_TICKET("4", "全电专票/数电专票"),
    ELECTRONIC_GENERAL_TICKET("5", "全电普票/数电普票"),
    ;

    private final String code;
    private final String desc;

    MetaInvoiceTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static MetaInvoiceTypeEnum fromCode(String code) {
        for (MetaInvoiceTypeEnum ambEnum : MetaInvoiceTypeEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        return null;
    }

    // 根据code获取枚举对象
    public static String getDescByCode(String code) {
        for (MetaInvoiceTypeEnum ambEnum : MetaInvoiceTypeEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum.getDesc();
            }
        }
        return "";
    }

    // 根据code获取枚举对象
    public static String getCodeByDesc(String desc) {
        for (MetaInvoiceTypeEnum ambEnum : MetaInvoiceTypeEnum.values()) {
            if (ambEnum.getDesc().equals(desc)) {
                return ambEnum.getCode();
            }
        }
        return "";
    }
}
