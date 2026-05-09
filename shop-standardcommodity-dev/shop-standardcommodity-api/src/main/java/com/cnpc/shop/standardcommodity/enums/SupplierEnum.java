package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
@Getter
public enum SupplierEnum {

    OFS("1000933140", "欧菲斯集团股份有限公司", "ofsSku"),
    DL("1000037808", "得力集团有限公司", "dlSku"),
    KLP("1000746703", "科力普科技集团股份有限公司", "klpSku"),
    STB("1000535329", "史泰博(上海)有限公司", "stbSku"),
    QX("1001016803", "深圳齐心集团股份有限公司", "qxSku"),
    JD("1000745999", "北京京东世纪信息技术有限公司", "jdSku"),
    CHZY("1001584398", "诚和致远科技集团有限公司", "chzySku"),
    HYYG("1000022940", "华油阳光(北京)商贸有限责任公司", "hyygSku"),
    XFS("1001619748", "鑫方盛数智科技股份有限公司", "xfsSku"),
    KLHK("1001033674", "中石油昆仑好客有限公司", "klhkSku"),
    XYZH("1000818565", "西域智慧供应链(上海)股份公司", "xyzhSku"),
    LXWL("1001143170", "领先未来科技集团有限公司", "lxwlSku");

    // 供应商编码
    private final String supplierCode;
    // 供应商全称
    private final String supplierName;

    private final String fieldName;

    SupplierEnum(String supplierCode, String supplierName, String fieldName) {
        this.supplierCode = supplierCode;
        this.supplierName = supplierName;
        this.fieldName = fieldName;
    }

    public static SupplierEnum getBySupplierName(String supplierName) {
        for (SupplierEnum enumItem : values()) {
            if (enumItem.getSupplierName().equals(supplierName)) {
                return enumItem;
            }
        }
        return null;
    }

    public static SupplierEnum getByFieldName(String fieldName) {
        for (SupplierEnum enumItem : values()) {
            if (enumItem.getFieldName().equals(fieldName)) {
                return enumItem;
            }
        }
        return null;
    }
}
