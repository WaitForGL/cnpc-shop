package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum NeedRequestAuditEnum {
//    STATE_CANCELLED("-2", "电商采购专员已取消"),
//    ENTERPRISE_STATE_REJECT("-1", "电商采购管理员驳回"),
//    STATE_UNCOMMITTED("0", "电商采购专员未提交"),
//    STATE_PENDING("1", "电商采购专员已提交"),
//    ENTERPRISE_STATE_PASS("11", "电商采购管理员已提交"),
//    ONLINE_RETAILERS_STATE_PASS("21", "电商运营专员已通过"),
//    ONLINE_RETAILERS_STATE_REJECT("22", "电商运营专员拒绝"),
//    ONLINE_RETAILERS_STATE_RETURN("23", "电商运营专员驳回"),
//    ONLINE_RETAILERS_STATE_TO_BE_CONFIRM("24", "运营专员待确认"),
//    ONLINE_RETAILERS_STATE_CONFIRMED("25", "运营专员报审已确认"),
//    GROUP_LEADER_STATE_FIRST_PASS("41", "组长单位初审已通过"),
//    GROUP_LEADER_STATE_FIRST_REJECT("42", "组长单位初审拒绝"),
//    GROUP_LEADER_STATE_FIRST_RETURN("43", "组长单位初审已驳回"),
//    GROUP_LEADER_STATE_COMMITED("44", "组长单位已提报总部"),
//    GROUP_LEADER_STATE_JOINT_REVIEW_RETURN("45", "组长单位会审驳回"),
//    HEADQUARTERS_STATE_REVIEW_FAILED("51", "评审未通过"),
//    HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED("52", "公示中"),
//    HEADQUARTERS_STATE_PUBLICLY_FAILED("53", "公示未通过"),
//    HEADQUARTERS_STATE_PUBLICLY_APPROVED("54", "公示已通过"),
    /**
     * 运营专员报审已确认状态移除（原二次排重操作）
     * 新的二次排重在组长单位初审通过后，发起评审前操作。所以只需要在发起评审时进行商品校验商品重复性即可。
     */
    STATE_CANCELLED("-2", "电商采购专员已取消"),
    ENTERPRISE_STATE_REJECT("-1", "电商采购管理员驳回"),
    STATE_UNCOMMITTED("0", "电商采购专员未提交"),
    STATE_PENDING("1", "电商采购专员已提交"),
    ENTERPRISE_STATE_PRE_LEVEL_PASS("10_1", "电商采购审核员审核通过"),
    ENTERPRISE_STATE_PRE_LEVEL_RETURN("10_2", "电商采购审核员审核驳回"),
    ENTERPRISE_STATE_PASS("11", "电商采购管理员已提交"),
    ENTERPRISE_STATE_LEVEL_PASS("11_1", "电商采购管理员多级审核通过"),
    ENTERPRISE_STATE_LEVEL_REJECT("11_2", "电商采购管理员多级审核驳回"),

    ONLINE_RETAILERS_PRE_PASS("15", "采购品类初审通过"),
    ONLINE_RETAILERS_PRE_REJECT("16", "采购品类初审拒绝"),
    ONLINE_RETAILERS_PRE_RETURN("17", "采购品类初审驳回"),
//    ONLINE_RETAILERS_PRE_PASS_PENDING("15_0", "采购品类初审通过待处理"),
    ONLINE_RETAILERS_PRE_LEVEL_PASS("15_1", "采购品类复核通过"),
    ONLINE_RETAILERS_PRE_LEVEL_RETURN("15_2", "采购品类复核驳回"),
    ONLINE_RETAILERS_PRE_LEVEL_REVIEW_PASS("15_10", "采购品类备审通过"),
    //历史状态:15_12
    ONLINE_RETAILERS_PRE_LEVEL_REVIEW_UN_PASS("15_12", "采购品类备审不同意"),
    ONLINE_RETAILERS_PRE_LEVEL_REVIEW_REJECT("15_11", "采购品类备审驳回"),


    ONLINE_RETAILERS_STATE_PASS("21", "电商运营专员已通过"),
    ONLINE_RETAILERS_STATE_REJECT("22", "电商运营专员拒绝"),
    ONLINE_RETAILERS_STATE_RETURN("23", "电商运营专员驳回"),
//    ONLINE_RETAILERS_STATE_TO_BE_CONFIRM("24", "运营专员待确认"),
    //    ONLINE_RETAILERS_STATE_CONFIRMED("25", "运营专员报审已确认"),
    ONLINE_RETAILERS_STATE_REVIEW_PASS("26", "运营复审通过"),
    ONLINE_RETAILERS_STATE_REVIEW_BACK("27", "运营复审驳回(到运营机构)"),
    ONLINE_RETAILERS_STATE_REVIEW_BACK_PRE("28", "运营复审驳回(到品类组)"),


    GROUP_LEADER_STATE_FIRST_PASS("41", "组长单位初审已通过"),
    //该状态可能不用
//    GROUP_LEADER_STATE_FIRST_REJECT("42", "组长单位初审拒绝"),
    GROUP_LEADER_STATE_FIRST_RETURN("43", "组长单位初审已驳回"),
    GROUP_LEADER_STATE_COMMITED("44", "组长单位已提报总部"),
//    GROUP_LEADER_STATE_FIRST_SHELF_REJECT("46", "组长单位初审上架驳回"),

    //该状态可能不用
    HEADQUARTERS_STATE_REVIEW_FAILED("51", "评审未通过"),
    HEADQUARTERS_STATE_RETURN("55", "工程和物装管理部评审驳回"),
    GROUP_LEADER_STATE_JOINT_REVIEW_RETURN("45", "工程和物装管理部会审驳回"),
    HEADQUARTERS_STATE_JOINT_REVIEW_PASS("56", "工程和物装管理部会审通过"),
    HEADQUARTERS_STATE_JOINT_REVIEW_FAILED("57", "工程和物装管理部会审未通过"),


    HEADQUARTERS_STATE_PUBLICLY_ANNOUNCED("52", "公示中"),
    HEADQUARTERS_STATE_PUBLICLY_FAILED("53", "公示未通过"),
    HEADQUARTERS_STATE_PUBLICLY_APPROVED("54", "公示已通过"),
    HEADQUARTERS_STATE_CONFIRM("60", "已发布"),
    ;
    private final String code;
    private final String desc;

    NeedRequestAuditEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static NeedRequestAuditEnum fromCode(String code) {
        for (NeedRequestAuditEnum ambEnum : NeedRequestAuditEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }

    /**
     * 根据code获取desc
     */
    public static String getDescByCode(String code) {
        for (NeedRequestAuditEnum stateEnum : NeedRequestAuditEnum.values()) {
            if (stateEnum.getCode().equals(code)) {
                return stateEnum.getDesc();
            }
        }
        return "";
    }
}
