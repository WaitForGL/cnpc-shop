package com.cnpc.shop.standardcommodity.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Getter;

/**
 *  商品mdg特性值待申请记录表
 * 【状态】枚举类型
 * @author LXT
 */
@Getter
public enum PendingMdgRecordStatusEnum {
    UNAPPLY ("0", "待申请"),
    APPLYING  ("1", "申请中"),
    PASSED ("2", "已通过"),
    REJECTED ("3", "已拒绝"),
    ;

    private final String code;
    private final String desc;

    PendingMdgRecordStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据code获取枚举对象
    public static PendingMdgRecordStatusEnum fromCode(String code) {
        for (PendingMdgRecordStatusEnum ambEnum : PendingMdgRecordStatusEnum.values()) {
            if (ambEnum.getCode().equals(code)) {
                return ambEnum;
            }
        }
        throw new IllegalArgumentException("No matching enum found for code: " + code);
    }

    /**
     * 根据code 得到状态名
     * @param code
     * @return
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (PendingMdgRecordStatusEnum order : PendingMdgRecordStatusEnum.values()) {
            if (StringUtils.equals(order.getCode(),code)) {
                result = order.getDesc();
                break;
            }
        }
        return result;
    }
}
