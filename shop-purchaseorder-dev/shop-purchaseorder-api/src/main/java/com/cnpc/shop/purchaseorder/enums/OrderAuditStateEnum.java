package com.cnpc.shop.purchaseorder.enums;

import lombok.Getter;

/**
 * 【超时原因】枚举类型
 * @author LXT
 */
@Getter
public enum OrderAuditStateEnum {

    /**
     * 未上传附件
     */
    PENDING("-3", "待处理"),
    /**
     * 已上传附件，未提交审核
     */
    UNSUBMITTED("-2", "待提交"),
    UNAUDITED("-1", "待审核"),    // 待审核
    ONE_LEADER_AUDIT_REJECT("0", "初审驳回"), // 审核驳回
    ONE_LEADER_AUDIT_PASS("1", "初审通过"),   // 待审核
    TWO_LEADER_AUDIT_REJECT("2", "复审驳回"), // 审核驳回
    TWO_LEADER_AUDIT_PASS("3", "复审通过"),   // 已审核
    NO_NEED_AUDIT("4", "无需审核")
    ;
    private final String code;
    private final String desc;

    OrderAuditStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OrderAuditStateEnum fromCode(String code) {
        for (OrderAuditStateEnum ambEnum : OrderAuditStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        return null;
    }

    // 根据code获取枚举对象
    public static String getDescByCode(String code) {
        for (OrderAuditStateEnum ambEnum : OrderAuditStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum.getDesc();
            }
        }
        return "";
    }

    // 根据code获取枚举对象
    public static String getCodeByDesc(String desc) {
        for (OrderAuditStateEnum ambEnum : OrderAuditStateEnum.values()) {
            if (ambEnum.getDesc().equals(desc)) {
                return ambEnum.getCode();
            }
        }
        return "";
    }
}
