package com.cnpc.shop.workorder.enums;

import lombok.Getter;

/**
 * @author LXT
 */
@Getter
public enum WorkOrderStatusEnum {
    /**
     * 整体工单状态 -1:已关单 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效
     * 问题工单状态：3:待处理 4:正在处理 6:待客户确认 7:已完成
     * 投诉工单状态：1:待审核 2:已驳回 3:待处理 4:正在处理 8.诉求执行中 9.诉求期到，投诉已生效 7:已完成（客户关单） -1:已关单(投诉专员确认不是投诉关单)
     */
    CLOSED("-1", "已关单"),
    UNAUDITED("1", "待审核"),
    REJECTED("2", "已驳回"),
    UNTREATED("3", "待处理"),
    PROCESSING("4", "正在处理"),
    REVOKED("5", "已撤销"),
    CUSTOMER_NOT_CONFIRMED("6", "待客户确认"),
    COMPLETED("7", "已完成"),
    CLAIM_IN_EXECUTION("8", "诉求执行中"),
    COMPLAINT_IN_EFFECT("9", "诉求期到，投诉已生效");

    private final String code;
    private final String desc;

    WorkOrderStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    /**
     * 根据code 得到对应的描述
     *
     * @param code
     * @return
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (WorkOrderStatusEnum order : WorkOrderStatusEnum.values()) {
            if (order.getCode().equals(code)) {
                result = order.getDesc();
                break;
            }
        }
        return result;
    }

    /**
     * 根据描述 得到对应的code
     *
     * @param desc
     * @return
     */
    public static String getCodeByDes(String desc) {
        String result = null;
        for (WorkOrderStatusEnum order : WorkOrderStatusEnum.values()) {
            if (order.getDesc().equals(desc)) {
                result = order.getCode();
                break;
            }
        }
        return result;
    }

    /**
     * 根据code 得到枚举
     *
     * @param code
     * @return
     */
    public static WorkOrderStatusEnum getEnumByCode(String code) {
        if (code == null) {
            return null;
        }
        for (WorkOrderStatusEnum trans : values()) {
            if (trans.getCode().equals(code)) {
                return trans;
            }
        }
        return null;
    }
}