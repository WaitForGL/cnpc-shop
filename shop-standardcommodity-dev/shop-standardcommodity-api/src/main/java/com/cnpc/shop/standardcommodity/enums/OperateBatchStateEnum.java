package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

/**
 * @ClassName OperateBatchStateEnum
 * @Description 操作批次状态枚举
 * @Author liu2Yuan
 * @Date 2025/3/4 17:51
 */
@Getter
public enum OperateBatchStateEnum {

    /**
     * 状态 :-1.未开始(等待组长单位发起评审)，0.待提交，1.已提交,2-已完成，3被驳回
     * 状态 :-2(排重中)，-1.未开始(等待组长单位发起评审)，0.评审进行中，1.已提交,2.已完成，3被驳回，4.专家评审结束(只有专家评审结束状态才能进行提交，否则不能提交)
     */
    BATCH_STATE_MERGING("-2", "排重中(创建评审批次后等待运营二次排重完成)"),
    BATCH_STATE_NOT_STARTED("-1", "未开始(运营二次排重完成，等待发起评审)"),
    BATCH_STATE_TO_BE_SUBMITTED("0", "评审进行中"),
    BATCH_STATE_SUBMITTED("1", "评审批次已提交"), // (不用了)
    BATCH_STATE_COMPLETED("2", "会审已完成"),
    BATCH_STATE_SEND_BACK("3", "被驳回"), // (不用了)
    BATCH_STATE_SEND_EXPERT_COMPLETED("4", "评审结束，会审中(只有评审结束状态才能进行提交，否则不能提交)"),
    BATCH_STATE_UNDER_PUBLIC_NOTICE("5", "公示中"),
    BATCH_STATE_PUBLIC_NOTICE_COMPLETED("6", "公示完成");

    private final String code;
    private final String desc;

    OperateBatchStateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static OperateBatchStateEnum fromCode(String code) {
        for (OperateBatchStateEnum ambEnum : OperateBatchStateEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
