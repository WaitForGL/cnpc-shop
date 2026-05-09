package com.cnpc.shop.standardcommodity.enums.adjust;

import lombok.Getter;

@Getter
public enum AdjustNeedRequestEnum {

    /**
     * 运营机构审核状态
     */
    STATE_UNCOMMITTED("0", "未提交"),
    STATE_PENDING("21", "运营专员审核通过"),
    ONLINE_RETAILERS_STATE_REVIEW_PASS("26", "运营复审通过"),
    ONLINE_RETAILERS_STATE_REVIEW_BACK("27", "运营复审驳回"),
    GROUP_LEADER_STATE_FIRST_PASS("41", "组长单位初审已通过"),

    //该状态
    GROUP_LEADER_STATE_FIRST_RETURN("43", "组长单位初审已驳回"),
    GROUP_LEADER_STATE_COMMITED("44", "组长单位已提报总部"),

    //该状态
    HEADQUARTERS_STATE_PUBLICLY_FAILED("53", "公示未通过"),
    HEADQUARTERS_STATE_PUBLICLY_APPROVED("54", "公示已通过"),
    HEADQUARTERS_STATE_RETURN("55", "工程和物装管理部驳回"),
    HEADQUARTERS_STATE_CONFIRM("60", "发布确认"),
    ;
    private final String code;
    private final String desc;

    AdjustNeedRequestEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static AdjustNeedRequestEnum fromCode(String code) {
        for (AdjustNeedRequestEnum ambEnum : AdjustNeedRequestEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
