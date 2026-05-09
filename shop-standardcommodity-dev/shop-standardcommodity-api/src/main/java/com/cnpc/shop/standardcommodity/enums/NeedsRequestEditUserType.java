package com.cnpc.shop.standardcommodity.enums;

import lombok.Getter;

@Getter
public enum NeedsRequestEditUserType {
    DEMAND_REPORTER("0", "电商采购专员"),
    ENTERPRISE_EC_ADMIN("1", "电商采购管理员"),
    ROLE_OPERATION_PRE("2_1", "电商品类审核员"),
    ROLE_OPERATION_CLERK("2", "电商运营专员"),
    ROLE_OPERATION_CLERK_REVIEW("5", "电商运营复审人员"),
    LEADER_UNIT("3", "组长单位"),
    GROUP_ENGINEERING_MATERIALS_EQUIPMENT("4", "集团工装部");

    private final String code;
    private final String desc;

    NeedsRequestEditUserType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static NeedsRequestEditUserType fromCode(String code) {
        for (NeedsRequestEditUserType ambEnum : NeedsRequestEditUserType.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }
}
